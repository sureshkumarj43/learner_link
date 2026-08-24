package com.techracine.hotel.service;

import com.techracine.hotel.model.*;
import com.techracine.hotel.repository.InvoiceRepository;
import com.techracine.hotel.service.impl.InvoiceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    @Test
    void generateInvoiceForBooking_computesTotalFromNightsAndRate() {
        Room room = Room.builder().id(1L).roomNumber("201").roomType(RoomType.SUITE)
                .nightlyRate(BigDecimal.valueOf(4000)).status(RoomStatus.OCCUPIED).build();
        Guest guest = Guest.builder().id(1L).fullName("Arjun Kumar").email("arjun@example.com").phone("9000000000").build();
        Booking booking = Booking.builder().id(1L).room(room).guest(guest)
                .checkInDate(LocalDate.of(2026, 9, 1))
                .checkOutDate(LocalDate.of(2026, 9, 4))
                .status(BookingStatus.CONFIRMED).build();

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice invoice = invoiceService.generateInvoiceForBooking(booking);

        assertThat(invoice.getNumberOfNights()).isEqualTo(3);
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(12000).setScale(2));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.UNPAID);
    }

    @Test
    void updateInvoiceStatus_marksInvoiceAsPaid() {
        Invoice invoice = Invoice.builder().id(1L).numberOfNights(2)
                .nightlyRate(BigDecimal.valueOf(1500)).totalAmount(BigDecimal.valueOf(3000))
                .status(InvoiceStatus.UNPAID).build();

        when(invoiceRepository.findById(1L)).thenReturn(java.util.Optional.of(invoice));
        ArgumentCaptor<Invoice> captor = ArgumentCaptor.forClass(Invoice.class);
        when(invoiceRepository.save(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        Invoice updated = invoiceService.updateInvoiceStatus(1L, InvoiceStatus.PAID);

        assertThat(updated.getStatus()).isEqualTo(InvoiceStatus.PAID);
        assertThat(captor.getValue().getStatus()).isEqualTo(InvoiceStatus.PAID);
    }
}
