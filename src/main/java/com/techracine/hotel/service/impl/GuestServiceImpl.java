package com.techracine.hotel.service.impl;

import com.techracine.hotel.dto.GuestRequest;
import com.techracine.hotel.exception.DuplicateResourceException;
import com.techracine.hotel.exception.ResourceNotFoundException;
import com.techracine.hotel.model.Guest;
import com.techracine.hotel.repository.GuestRepository;
import com.techracine.hotel.service.GuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuestServiceImpl implements GuestService {

    private final GuestRepository guestRepository;

    @Override
    @Transactional
    public Guest createGuest(GuestRequest request) {
        if (guestRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A guest with this email already exists: " + request.getEmail());
        }
        Guest guest = Guest.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .idProofNumber(request.getIdProofNumber())
                .build();
        return guestRepository.save(guest);
    }

    @Override
    public Guest getGuestById(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Guest", id));
    }

    @Override
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }

    @Override
    @Transactional
    public Guest updateGuest(Long id, GuestRequest request) {
        Guest guest = getGuestById(id);

        if (!guest.getEmail().equals(request.getEmail()) && guestRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A guest with this email already exists: " + request.getEmail());
        }

        guest.setFullName(request.getFullName());
        guest.setEmail(request.getEmail());
        guest.setPhone(request.getPhone());
        guest.setAddress(request.getAddress());
        guest.setIdProofNumber(request.getIdProofNumber());
        return guestRepository.save(guest);
    }

    @Override
    @Transactional
    public void deleteGuest(Long id) {
        Guest guest = getGuestById(id);
        guestRepository.delete(guest);
    }
}
