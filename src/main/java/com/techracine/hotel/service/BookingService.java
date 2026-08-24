package com.techracine.hotel.service;

import com.techracine.hotel.dto.BookingRequest;
import com.techracine.hotel.model.Booking;
import com.techracine.hotel.model.BookingStatus;

import java.util.List;

public interface BookingService {
    Booking createBooking(BookingRequest request);
    Booking getBookingById(Long id);
    List<Booking> getAllBookings();
    List<Booking> getBookingsByGuest(Long guestId);
    List<Booking> getBookingsByRoom(Long roomId);
    Booking updateBookingStatus(Long id, BookingStatus status);
    Booking updateBooking(Long id, BookingRequest request);
    void cancelBooking(Long id);
}
