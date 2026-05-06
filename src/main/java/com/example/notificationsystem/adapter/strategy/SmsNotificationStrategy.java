package com.example.notificationsystem.adapter.strategy;

import com.example.notificationsystem.application.exception.NotificationDeliveryException;
import com.example.notificationsystem.application.port.NotificationStrategy;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public final class SmsNotificationStrategy implements NotificationStrategy {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationStrategy.class);

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void send(User user, String message) {
        if (user.phone().isBlank()) {
            throw new NotificationDeliveryException("User does not have a phone number");
        }
        log.info("SMS sent to {} at {}: {}", user.name(), user.phone(), message);
    }
}
