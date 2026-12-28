package com.eventhubindia.payment.controller;

import com.eventhubindia.payment.entity.Payment;
import com.eventhubindia.payment.repository.PaymentRepository;
import com.razorpay.Utils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

/**
 * Receives server-to-server webhook calls from Razorpay (payment.captured,
 * payment.failed, etc). This is a safety net in addition to the client-driven
 * /payments/verify flow - webhooks fire even if the customer closes their
 * browser right after paying, so the booking still gets confirmed correctly.
 *
 * Registered as public in SecurityConfig (no JWT - Razorpay can't send one),
 * but every call is signature-verified against app.razorpay.webhook-secret
 * before anything is trusted.
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payments", description = "Razorpay order creation, verification, invoices, refunds")
public class WebhookController {

    private final PaymentRepository paymentRepository;

    @Value("${app.razorpay.webhook-secret:}")
    private String webhookSecret;

    @PostMapping("/webhook")
    @Operation(summary = "Razorpay server-to-server webhook receiver (not called by the frontend directly)")
    @Transactional
    public ResponseEntity<String> handleWebhook(
            @RequestBody String rawBody,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature
    ) {
        if (webhookSecret.isBlank()) {
            log.warn("Received a Razorpay webhook call but app.razorpay.webhook-secret is not configured - ignoring.");
            return ResponseEntity.ok("ignored - webhook not configured");
        }

        try {
            Utils.verifyWebhookSignature(rawBody, signature, webhookSecret);
        } catch (Exception e) {
            log.warn("Webhook signature verification failed: {}", e.getMessage());
            return ResponseEntity.status(400).body("invalid signature");
        }

        JSONObject payload = new JSONObject(rawBody);
        String event = payload.optString("event", "");

        if ("payment.captured".equals(event)) {
            String razorpayOrderId = payload.getJSONObject("payload")
                    .getJSONObject("payment").getJSONObject("entity").optString("order_id");

            paymentRepository.findByRazorpayOrderId(razorpayOrderId).ifPresent(payment -> {
                if (payment.getStatus() != Payment.PaymentStatus.PAID) {
                    payment.setStatus(Payment.PaymentStatus.PAID);
                    payment.setPaidAt(OffsetDateTime.now());
                    paymentRepository.save(payment);
                    log.info("Webhook confirmed payment {} as PAID (order {})", payment.getId(), razorpayOrderId);
                }
            });
        }

        return ResponseEntity.ok("ok");
    }
}
