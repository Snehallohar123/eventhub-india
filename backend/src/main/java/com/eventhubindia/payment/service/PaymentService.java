package com.eventhubindia.payment.service;

import com.eventhubindia.booking.entity.Booking;
import com.eventhubindia.booking.repository.BookingRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.payment.dto.PaymentDtos;
import com.eventhubindia.payment.entity.Payment;
import com.eventhubindia.payment.entity.Payout;
import com.eventhubindia.payment.entity.Refund;
import com.eventhubindia.payment.repository.PaymentRepository;
import com.eventhubindia.payment.repository.PayoutRepository;
import com.eventhubindia.payment.repository.RefundRepository;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PayoutRepository payoutRepository;
    private final RefundRepository refundRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RazorpayService razorpayService;
    private final InvoiceService invoiceService;

    @Transactional
    public PaymentDtos.OrderResponse createOrder(UUID customerUserId, PaymentDtos.CreateOrderRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomer().getId().equals(customerUserId)) {
            throw new BusinessRuleException("This booking does not belong to you");
        }

        if (booking.getStatus() != Booking.BookingStatus.ACCEPTED && booking.getStatus() != Booking.BookingStatus.REQUESTED) {
            throw new BusinessRuleException("Cannot pay for a booking in status " + booking.getStatus());
        }

        BigDecimal amount = request.getAmount() != null ? request.getAmount() : booking.getTotalAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Payment amount must be greater than zero");
        }

        RazorpayService.CreatedOrder order = razorpayService.createOrder(amount, "booking_" + booking.getId());

        Payment payment = Payment.builder()
                .booking(booking)
                .razorpayOrderId(order.orderId())
                .amount(amount)
                .currency("INR")
                .status(Payment.PaymentStatus.CREATED)
                .build();
        payment = paymentRepository.save(payment);

        return PaymentDtos.OrderResponse.builder()
                .razorpayOrderId(order.orderId())
                .razorpayKeyId(razorpayService.getKeyId())
                .amount(amount)
                .currency("INR")
                .paymentRecordId(payment.getId())
                .build();
    }

    /**
     * Called by the frontend after Razorpay's checkout succeeds client-side.
     * Verifies the signature server-side (never trust the client alone),
     * marks the payment PAID, auto-confirms the booking, generates an
     * invoice, and creates a pending payout record for the vendor.
     */
    @Transactional
    public PaymentDtos.PaymentDto verifyPayment(PaymentDtos.VerifyPaymentRequest request) {
        Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for this order"));

        boolean valid = razorpayService.verifySignature(
                request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());

        if (!valid) {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            paymentRepository.save(payment);
            throw new BusinessRuleException("Payment signature verification failed - this payment could not be trusted");
        }

        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setStatus(Payment.PaymentStatus.PAID);
        payment.setPaidAt(OffsetDateTime.now());
        payment = paymentRepository.save(payment);

        Booking booking = payment.getBooking();
        if (booking.getStatus() == Booking.BookingStatus.ACCEPTED) {
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            booking.setAdvanceAmount(payment.getAmount());
            bookingRepository.save(booking);
        }

        invoiceService.generateForBooking(booking);

        Payout payout = Payout.builder()
                .vendor(booking.getVendor())
                .booking(booking)
                .amount(booking.getVendorPayoutAmount() != null ? booking.getVendorPayoutAmount() : BigDecimal.ZERO)
                .status(Payout.PayoutStatus.PENDING)
                .build();
        payoutRepository.save(payout);

        return toDto(payment);
    }

    @Transactional
    public void refund(UUID adminUserId, UUID paymentId, PaymentDtos.RefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (payment.getStatus() != Payment.PaymentStatus.PAID) {
            throw new BusinessRuleException("Only a PAID payment can be refunded (current status: " + payment.getStatus() + ")");
        }
        if (request.getAmount().compareTo(payment.getAmount()) > 0) {
            throw new BusinessRuleException("Refund amount cannot exceed the original payment amount");
        }

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));

        razorpayService.issueRefund(payment.getRazorpayPaymentId(), request.getAmount());

        Refund refund = Refund.builder()
                .payment(payment)
                .amount(request.getAmount())
                .reason(request.getReason())
                .status(Refund.RefundStatus.PROCESSED)
                .processedBy(admin)
                .build();
        refundRepository.save(refund);

        if (request.getAmount().compareTo(payment.getAmount()) == 0) {
            payment.setStatus(Payment.PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
        }
    }

    private PaymentDtos.PaymentDto toDto(Payment payment) {
        return PaymentDtos.PaymentDto.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus().name())
                .method(payment.getMethod())
                .build();
    }
}
