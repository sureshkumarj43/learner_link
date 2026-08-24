package com.techracine.hotel.service.impl;

import com.techracine.hotel.dto.BookingRequest;
import com.techracine.hotel.exception.BookingConflictException;
import com.techracine.hotel.exception.ResourceNotFoundException;
import com.techracine.hotel.model.*;
import com.techracine.hotel.repository.BookingRepository;
import com.techracine.hotel.repository.GuestRepository;
import com.techracine.hotel.repository.RoomRepository;
import com.techracine.hotel.service.BookingService;
import com.techracine.hotel.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final InvoiceService invoiceService;

    @Override
    @Transactional
    public Booking createBooking(BookingRequest request) {
        validateDateRange(request.getCheckInDate(), request.getCheckOutDate());

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Room", request.getRoomId()));
        Guest guest = guestRepository.findById(request.getGuestId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Guest", request.getGuestId()));

        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new BookingConflictException("Room " + room.getRoomNumber() + " is under maintenance and cannot be booked");
        }

        assertNoOverlap(room.getId(), request.getCheckInDate(), request.getCheckOutDate(), null);

        Booking booking = Booking.builder()
                .room(room)
                .guest(guest)
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .numberOfGuests(request.getNumberOfGuests())
                .status(BookingStatus.CONFIRMED)
                .build();

        Booking saved = bookingRepository.save(booking);

        // Auto-generate the invoice from stay duration & room rate
        invoiceService.generateInvoiceForBooking(saved);

        room.setStatus(RoomStatus.OCCUPIED);
        roomRepository.save(room);

        return saved;
    }

    @Override
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Booking", id));
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingsByGuest(Long guestId) {
        return bookingRepository.findByGuestId(guestId);
    }

    @Override
    public List<Booking> getBookingsByRoom(Long roomId) {
        return bookingRepository.findByRoomId(roomId);
    }

    @Override
    @Transactional
    public Booking updateBookingStatus(Long id, BookingStatus status) {
        Booking booking = getBookingById(id);
        booking.setStatus(status);

        if (status == BookingStatus.CHECKED_OUT || status == BookingStatus.CANCELLED) {
            Room room = booking.getRoom();
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
        }

        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking updateBooking(Long id, BookingRequest request) {
        Booking booking = getBookingById(id);
        validateDateRange(request.getCheckInDate(), request.getCheckOutDate());

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Room", request.getRoomId()));
        Guest guest = guestRepository.findById(request.getGuestId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Guest", request.getGuestId()));

        assertNoOverlap(room.getId(), request.getCheckInDate(), request.getCheckOutDate(), booking.getId());

        booking.setRoom(room);
        booking.setGuest(guest);
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setNumberOfGuests(request.getNumberOfGuests());

        Booking saved = bookingRepository.save(booking);
        invoiceService.regenerateInvoiceForBooking(saved);
        return saved;
    }

    @Override
    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        Room room = booking.getRoom();
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);
    }

    private void validateDateRange(java.time.LocalDate checkIn, java.time.LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
    }

    /**
     * Enforces the "no double booking" rule: a room cannot have two active
     * (non-cancelled) bookings with overlapping date ranges.
     */
    private void assertNoOverlap(Long roomId, java.time.LocalDate checkIn, java.time.LocalDate checkOut, Long excludeBookingId) {
        List<Booking> overlapping = excludeBookingId == null
                ? bookingRepository.findOverlappingBookings(roomId, checkIn, checkOut)
                : bookingRepository.findOverlappingBookingsExcluding(roomId, checkIn, checkOut, excludeBookingId);

        if (!overlapping.isEmpty()) {
            throw new BookingConflictException(
                    "Room is already booked for an overlapping date range between " + checkIn + " and " + checkOut);
        }
    }
}
