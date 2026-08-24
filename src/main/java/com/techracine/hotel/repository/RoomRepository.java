package com.techracine.hotel.repository;

import com.techracine.hotel.model.Room;
import com.techracine.hotel.model.RoomStatus;
import com.techracine.hotel.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room> findByStatus(RoomStatus status);
    List<Room> findByRoomType(RoomType roomType);
    boolean existsByRoomNumber(String roomNumber);
}
