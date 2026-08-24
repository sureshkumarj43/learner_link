package com.techracine.hotel.service.impl;

import com.techracine.hotel.dto.RoomRequest;
import com.techracine.hotel.exception.DuplicateResourceException;
import com.techracine.hotel.exception.ResourceNotFoundException;
import com.techracine.hotel.model.Room;
import com.techracine.hotel.model.RoomStatus;
import com.techracine.hotel.repository.RoomRepository;
import com.techracine.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public Room createRoom(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new DuplicateResourceException("Room number already exists: " + request.getRoomNumber());
        }
        Room room = Room.builder()
                .roomNumber(request.getRoomNumber())
                .roomType(request.getRoomType())
                .nightlyRate(request.getNightlyRate())
                .status(request.getStatus() != null ? request.getStatus() : RoomStatus.AVAILABLE)
                .capacity(request.getCapacity())
                .floor(request.getFloor())
                .build();
        return roomRepository.save(room);
    }

    @Override
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Room", id));
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public List<Room> getRoomsByStatus(RoomStatus status) {
        return roomRepository.findByStatus(status);
    }

    @Override
    @Transactional
    public Room updateRoom(Long id, RoomRequest request) {
        Room room = getRoomById(id);

        if (!room.getRoomNumber().equals(request.getRoomNumber())
                && roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new DuplicateResourceException("Room number already exists: " + request.getRoomNumber());
        }

        room.setRoomNumber(request.getRoomNumber());
        room.setRoomType(request.getRoomType());
        room.setNightlyRate(request.getNightlyRate());
        if (request.getStatus() != null) {
            room.setStatus(request.getStatus());
        }
        room.setCapacity(request.getCapacity());
        room.setFloor(request.getFloor());
        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room room = getRoomById(id);
        roomRepository.delete(room);
    }
}
