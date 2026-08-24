package com.techracine.hotel.service;

import com.techracine.hotel.model.Booking;
import com.techracine.hotel.model.Invoice;
import com.techracine.hotel.model.InvoiceStatus;

import java.util.List;

public interface InvoiceService {
    Invoice generateInvoiceForBooking(Booking booking);
    Invoice regenerateInvoiceForBooking(Booking booking);
    Invoice getInvoiceById(Long id);
    Invoice getInvoiceByBookingId(Long bookingId);
    List<Invoice> getAllInvoices();
    Invoice updateInvoiceStatus(Long id, InvoiceStatus status);
}
