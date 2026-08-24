package com.techracine.hotel.repository;

import com.techracine.hotel.model.Booking;
import com.techracine.hotel.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByGuestId(Long guestId);

    List<Booking> findByRoomId(Long roomId);

    List<Booking> findByStatus(BookingStatus status);

    /**
     * Finds bookings for a room that overlap with the given date range and
     * are not cancelled. Used to enforce the no-double-booking rule.
     * Overlap condition: existing.checkIn < newCheckOut AND existing.checkOut > newCheckIn
     */
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status <> com.techracine.hotel.model.BookingStatus.CANCELLED " +
           "AND b.checkInDate < :checkOutDate AND b.checkOutDate > :checkInDate")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId,
                                           @Param("checkInDate") LocalDate checkInDate,
                                           @Param("checkOutDate") LocalDate checkOutDate);

    /**
     * Same as above but excludes a given booking id — used when updating an
     * existing booking so it doesn't conflict with itself.
     */
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND b.id <> :excludeBookingId " +
           "AND b.status <> com.techracine.hotel.model.BookingStatus.CANCELLED " +
           "AND b.checkInDate < :checkOutDate AND b.checkOutDate > :checkInDate")
    List<Booking> findOverlappingBookingsExcluding(@Param("roomId") Long roomId,
                                                     @Param("checkInDate") LocalDate checkInDate,
                                                     @Param("checkOutDate") LocalDate checkOutDate,
                                                     @Param("excludeBookingId") Long excludeBookingId);
}
