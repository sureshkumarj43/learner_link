package com.techracine.hotel.service.impl;

import com.techracine.hotel.exception.ResourceNotFoundException;
import com.techracine.hotel.model.Booking;
import com.techracine.hotel.model.Invoice;
import com.techracine.hotel.model.InvoiceStatus;
import com.techracine.hotel.repository.InvoiceRepository;
import com.techracine.hotel.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;

    @Override
    @Transactional
    public Invoice generateInvoiceForBooking(Booking booking) {
        int nights = (int) ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        BigDecimal rate = booking.getRoom().getNightlyRate();
        BigDecimal total = rate.multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);

        Invoice invoice = Invoice.builder()
                .booking(booking)
                .numberOfNights(nights)
                .nightlyRate(rate)
                .totalAmount(total)
                .status(InvoiceStatus.UNPAID)
                .build();

        return invoiceRepository.save(invoice);
    }

    @Override
    @Transactional
    public Invoice regenerateInvoiceForBooking(Booking booking) {
        Invoice existing = invoiceRepository.findByBookingId(booking.getId()).orElse(null);

        int nights = (int) ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        BigDecimal rate = booking.getRoom().getNightlyRate();
        BigDecimal total = rate.multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);

        if (existing == null) {
            return generateInvoiceForBooking(booking);
        }

        existing.setNumberOfNights(nights);
        existing.setNightlyRate(rate);
        existing.setTotalAmount(total);
        return invoiceRepository.save(existing);
    }

    @Override
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Invoice", id));
    }

    @Override
    public Invoice getInvoiceByBookingId(Long bookingId) {
        return invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for booking id: " + bookingId));
    }

    @Override
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    @Override
    @Transactional
    public Invoice updateInvoiceStatus(Long id, InvoiceStatus status) {
        Invoice invoice = getInvoiceById(id);
        invoice.setStatus(status);
        return invoiceRepository.save(invoice);
    }
}
