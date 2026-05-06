package com.example.notificationsystem.adapter.strategy;

import com.example.notificationsystem.application.port.NotificationStrategy;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public final class PushNotificationStrategy implements NotificationStrategy {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationStrategy.class);

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.PUSH;
    }

    @Override
    public void send(User user, String message) {
        log.info("Push notification sent to {}: {}", user.name(), message);
    }
}
