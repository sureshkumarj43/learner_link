package com.techracine.hotel.service;

import com.techracine.hotel.dto.BookingRequest;
import com.techracine.hotel.exception.BookingConflictException;
import com.techracine.hotel.exception.ResourceNotFoundException;
import com.techracine.hotel.model.*;
import com.techracine.hotel.repository.BookingRepository;
import com.techracine.hotel.repository.GuestRepository;
import com.techracine.hotel.repository.RoomRepository;
import com.techracine.hotel.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private GuestRepository guestRepository;
    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private Room room;
    private Guest guest;
    private BookingRequest request;

    @BeforeEach
    void setUp() {
        room = Room.builder()
                .id(1L)
                .roomNumber("101")
                .roomType(RoomType.DELUXE)
                .nightlyRate(BigDecimal.valueOf(2500))
                .status(RoomStatus.AVAILABLE)
                .build();

        guest = Guest.builder()
                .id(1L)
                .fullName("Priya Raman")
                .email("priya@example.com")
                .phone("9876543210")
                .build();

        request = new BookingRequest();
        request.setRoomId(1L);
        request.setGuestId(1L);
        request.setCheckInDate(LocalDate.now().plusDays(1));
        request.setCheckOutDate(LocalDate.now().plusDays(4));
        request.setNumberOfGuests(2);
    }

    @Test
    void createBooking_success_savesBookingAndGeneratesInvoice() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest));
        when(bookingRepository.findOverlappingBookings(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(10L);
            return b;
        });

        Booking result = bookingService.createBooking(request);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        verify(invoiceService, times(1)).generateInvoiceForBooking(result);
        verify(roomRepository).save(argThat(r -> r.getStatus() == RoomStatus.OCCUPIED));
    }

    @Test
    void createBooking_overlappingDates_throwsBookingConflictException() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest));

        Booking existing = Booking.builder().id(5L).room(room).guest(guest)
                .checkInDate(request.getCheckInDate()).checkOutDate(request.getCheckOutDate())
                .status(BookingStatus.CONFIRMED).build();
        when(bookingRepository.findOverlappingBookings(anyLong(), any(), any()))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> bookingService.createBooking(request))
                .isInstanceOf(BookingConflictException.class)
                .hasMessageContaining("already booked");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_roomUnderMaintenance_throwsBookingConflictException() {
        room.setStatus(RoomStatus.MAINTENANCE);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(guestRepository.findById(1L)).thenReturn(Optional.of(guest));

        assertThatThrownBy(() -> bookingService.createBooking(request))
                .isInstanceOf(BookingConflictException.class)
                .hasMessageContaining("maintenance");
    }

    @Test
    void createBooking_checkOutBeforeCheckIn_throwsIllegalArgumentException() {
        request.setCheckOutDate(request.getCheckInDate().minusDays(1));

        assertThatThrownBy(() -> bookingService.createBooking(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Check-out date must be after check-in date");

        verifyNoInteractions(roomRepository, guestRepository, bookingRepository);
    }

    @Test
    void createBooking_roomNotFound_throwsResourceNotFoundException() {
        when(roomRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.createBooking(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Room");
    }

    @Test
    void cancelBooking_setsStatusCancelledAndFreesRoom() {
        Booking booking = Booking.builder().id(7L).room(room).guest(guest)
                .checkInDate(LocalDate.now()).checkOutDate(LocalDate.now().plusDays(2))
                .status(BookingStatus.CONFIRMED).build();
        room.setStatus(RoomStatus.OCCUPIED);
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        bookingService.cancelBooking(7L);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(room.getStatus()).isEqualTo(RoomStatus.AVAILABLE);
        verify(roomRepository).save(room);
    }

    @Test
    void getBookingById_notFound_throwsResourceNotFoundException() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getBookingById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
