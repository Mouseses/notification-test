package com.example.notificationsystem.adapter.strategy;

import com.example.notificationsystem.application.exception.NotificationDeliveryException;
import com.example.notificationsystem.application.port.NotificationStrategy;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public final class EmailNotificationStrategy implements NotificationStrategy {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationStrategy.class);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(User user, String message) {
        if (!EMAIL_PATTERN.matcher(user.email()).matches()) {
            throw new NotificationDeliveryException("User does not have a valid email address");
        }
        log.info("Email sent to {} at {}: {}", user.name(), user.email(), message);
    }
}
