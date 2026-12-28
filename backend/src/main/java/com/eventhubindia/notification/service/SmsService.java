package com.eventhubindia.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Placeholder SMS sender. No provider is wired in yet (MSG91 and Twilio
 * are both reasonable choices for Indian phone numbers - MSG91 tends to
 * be cheaper/faster for India-only traffic). Until app.sms.enabled=true
 * and a real provider integration is added here, sends are logged and
 * skipped, matching the same graceful-degradation pattern used by
 * EmailService/CloudinaryService/RazorpayService.
 *
 * This also backs the Mobile OTP login flow mentioned in the original
 * spec (auth/otp/*), which is still a follow-up on top of this module -
 * once a real provider is chosen, OtpService in the auth module would
 * call send() here instead of the current placeholder state.
 */
@Service
@Slf4j
public class SmsService {

    @Value("${app.sms.enabled:false}")
    private boolean enabled;

    public void send(String phoneNumber, String message) {
        if (!enabled) {
            log.info("[SMS disabled - app.sms.enabled=false] would send to {}: {}", phoneNumber, message);
            return;
        }
        // TODO: wire a real provider (MSG91 or Twilio) here once app.sms.enabled=true.
        log.warn("app.sms.enabled=true but no SMS provider is implemented yet - message to {} was not sent", phoneNumber);
    }
}
