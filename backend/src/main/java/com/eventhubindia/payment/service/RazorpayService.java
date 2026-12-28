package com.eventhubindia.payment.service;

import com.eventhubindia.common.exception.BusinessRuleException;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Thin wrapper around the Razorpay SDK. Reads credentials from
 * app.razorpay.* in application-dev.yml — fill those in with real
 * test-mode keys from your Razorpay dashboard (razorpay.com -> Settings
 * -> API Keys) to make payments actually work. Until then, order
 * creation fails with a clear error rather than silently doing nothing.
 */
@Service
@Slf4j
public class RazorpayService {

    private final RazorpayClient client;
    private final boolean configured;
    private final String keyId;
    private final String keySecret;

    public RazorpayService(
            @Value("${app.razorpay.key-id:}") String keyId,
            @Value("${app.razorpay.key-secret:}") String keySecret
    ) {
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.configured = !keyId.isBlank() && !keySecret.isBlank();

        if (configured) {
            try {
                this.client = new RazorpayClient(keyId, keySecret);
            } catch (RazorpayException e) {
                throw new IllegalStateException("Failed to initialize Razorpay client: " + e.getMessage(), e);
            }
        } else {
            this.client = null;
            log.warn("Razorpay is not configured (app.razorpay.* is empty). "
                    + "Payment endpoints will reject requests until real credentials are added to application-dev.yml.");
        }
    }

    /** Amount is converted to paise (smallest INR unit) internally, matching Razorpay's API. */
    public CreatedOrder createOrder(BigDecimal amountInRupees, String receipt) {
        requireConfigured();
        try {
            int amountInPaise = amountInRupees.movePointRight(2).intValueExact();

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", receipt);

            com.razorpay.Order order = client.orders.create(orderRequest);
            return new CreatedOrder(order.get("id"), amountInRupees);
        } catch (RazorpayException e) {
            throw new BusinessRuleException("Failed to create Razorpay order: " + e.getMessage());
        }
    }

    public boolean verifySignature(String orderId, String paymentId, String signature) {
        requireConfigured();
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", orderId);
            options.put("razorpay_payment_id", paymentId);
            options.put("razorpay_signature", signature);
            return Utils.verifyPaymentSignature(options, keySecret);
        } catch (RazorpayException e) {
            log.error("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }

    public String issueRefund(String razorpayPaymentId, BigDecimal amountInRupees) {
        requireConfigured();
        try {
            int amountInPaise = amountInRupees.movePointRight(2).intValueExact();
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", amountInPaise);

            com.razorpay.Refund refund = client.payments.refund(razorpayPaymentId, refundRequest);
            return refund.get("id");
        } catch (RazorpayException e) {
            throw new BusinessRuleException("Failed to issue refund: " + e.getMessage());
        }
    }

    public boolean isConfigured() {
        return configured;
    }

    /** Public key id only (never the secret) - safe to hand to the frontend's Razorpay Checkout widget. */
    public String getKeyId() {
        return keyId;
    }

    private void requireConfigured() {
        if (!configured) {
            throw new BusinessRuleException(
                    "Payments are not configured yet. Add your Razorpay key-id/key-secret "
                            + "to application-dev.yml (see app.razorpay.* placeholders). "
                            + "Get free test-mode keys at razorpay.com -> Settings -> API Keys.");
        }
    }

    public record CreatedOrder(String orderId, BigDecimal amount) {
    }
}
