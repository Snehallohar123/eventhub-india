package com.eventhubindia.payment.service;

import com.eventhubindia.booking.entity.Booking;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.payment.dto.PaymentDtos;
import com.eventhubindia.payment.entity.Invoice;
import com.eventhubindia.payment.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.UUID;

/**
 * Generates an invoice record per booking once payment is verified.
 *
 * PDF generation and upload to S3 (pdf_url_s3) is intentionally NOT wired
 * up yet - it needs AWS credentials the same way Cloudinary/Razorpay do,
 * and a real invoice template. For now this creates the DB record with a
 * sequential-looking invoice number so downstream code (booking dashboards,
 * "download invoice" buttons) has a stable id/number to reference; the PDF
 * itself can be generated on demand by a future endpoint once S3 is wired.
 */
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    @Transactional
    public void generateForBooking(Booking booking) {
        if (invoiceRepository.findByBookingId(booking.getId()).isPresent()) {
            return; // already generated, e.g. if verifyPayment somehow ran twice
        }

        String invoiceNumber = "INV-" + Year.now().getValue() + "-" + booking.getId().toString().substring(0, 8).toUpperCase();

        Invoice invoice = Invoice.builder()
                .booking(booking)
                .invoiceNumber(invoiceNumber)
                .pdfUrlS3(null) // see class-level note
                .build();
        invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public PaymentDtos.InvoiceDto getForBooking(UUID bookingId) {
        Invoice invoice = invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("No invoice found for this booking yet - payment may not be completed"));

        return PaymentDtos.InvoiceDto.builder()
                .id(invoice.getId())
                .bookingId(bookingId)
                .invoiceNumber(invoice.getInvoiceNumber())
                .pdfUrl(invoice.getPdfUrlS3())
                .build();
    }
}
