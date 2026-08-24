package com.techracine.hotel.service;

import com.techracine.hotel.dto.RoomRequest;
import com.techracine.hotel.model.Room;
import com.techracine.hotel.model.RoomStatus;

import java.util.List;

public interface RoomService {
    Room createRoom(RoomRequest request);
    Room getRoomById(Long id);
    List<Room> getAllRooms();
    List<Room> getRoomsByStatus(RoomStatus status);
    Room updateRoom(Long id, RoomRequest request);
    void deleteRoom(Long id);
}
