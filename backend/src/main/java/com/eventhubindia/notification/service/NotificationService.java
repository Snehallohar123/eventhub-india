package com.eventhubindia.notification.service;

import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.notification.dto.NotificationDto;
import com.eventhubindia.notification.entity.Notification;
import com.eventhubindia.notification.repository.NotificationRepository;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Central place other modules call to notify a user. Always writes an
 * IN_APP notification record (so it shows in a notification bell/list
 * regardless of channel), and additionally dispatches via email/SMS when
 * requested. Other services (booking, vendor approval, payment, chat)
 * call this rather than hitting EmailService/SmsService directly, so the
 * in-app record and the external send always stay consistent.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    @Transactional
    public void notify(UUID userId, String type, String title, String body, Notification.Channel channel) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .body(body)
                .channel(channel)
                .read(false)
                .build();
        notificationRepository.save(notification);

        switch (channel) {
            case EMAIL -> emailService.send(user.getEmail(), title, body);
            case SMS -> smsService.send(user.getPhone(), title + ": " + body);
            case PUSH, IN_APP -> {
                // PUSH: no push provider (FCM/APNS) wired yet - in-app record above covers it for now.
                // IN_APP: the notification row itself IS the delivery, nothing further to do.
            }
        }
    }

    /** Convenience overload for the common case: write only an in-app record, no external send. */
    @Transactional
    public void notifyInApp(UUID userId, String type, String title, String body) {
        notify(userId, type, title, body, Notification.Channel.IN_APP);
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> getForUser(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markRead(UUID userId, UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new BusinessRuleException("This notification does not belong to you");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private NotificationDto toDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .body(notification.getBody())
                .read(notification.isRead())
                .channel(notification.getChannel().name())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
