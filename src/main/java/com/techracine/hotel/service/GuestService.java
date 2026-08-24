package com.techracine.hotel.service;

import com.techracine.hotel.dto.GuestRequest;
import com.techracine.hotel.model.Guest;

import java.util.List;

public interface GuestService {
    Guest createGuest(GuestRequest request);
    Guest getGuestById(Long id);
    List<Guest> getAllGuests();
    Guest updateGuest(Long id, GuestRequest request);
    void deleteGuest(Long id);
}
