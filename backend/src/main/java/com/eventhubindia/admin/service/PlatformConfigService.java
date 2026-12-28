package com.eventhubindia.admin.service;

import com.eventhubindia.admin.entity.PlatformConfig;
import com.eventhubindia.admin.repository.PlatformConfigRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PlatformConfigService {

    private final PlatformConfigRepository platformConfigRepository;

    @Transactional
    public void updateCommissionPercent(String commissionPercentStr) {
        BigDecimal value;
        try {
            value = new BigDecimal(commissionPercentStr);
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("commissionPercent must be a valid number");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessRuleException("commissionPercent must be between 0 and 100");
        }

        PlatformConfig config = platformConfigRepository.findByKey(PlatformConfig.DEFAULT_COMMISSION_PERCENT)
                .orElse(PlatformConfig.builder()
                        .key(PlatformConfig.DEFAULT_COMMISSION_PERCENT)
                        .description("Default commission % applied to new bookings")
                        .build());

        config.setValue(value.toPlainString());
        platformConfigRepository.save(config);

        // NOTE: BookingService currently reads its default commission from
        // app.booking.default-commission-percent in application.yml at
        // startup, not from this table live. Wiring BookingService to read
        // from here on every booking (instead of the static yml value) is a
        // follow-up once this endpoint is confirmed working - flagging this
        // explicitly rather than silently leaving it half-connected.
    }

    @Transactional(readOnly = true)
    public String getCommissionPercent() {
        return platformConfigRepository.findByKey(PlatformConfig.DEFAULT_COMMISSION_PERCENT)
                .map(PlatformConfig::getValue)
                .orElse(null);
    }
}
