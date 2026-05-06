package com.example.notificationsystem.application.service;

import com.example.notificationsystem.application.exception.UnsupportedNotificationChannelException;
import com.example.notificationsystem.application.port.NotificationStrategy;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class NotificationStrategyResolver {

    private final Map<NotificationChannel, NotificationStrategy> strategies;

    public NotificationStrategyResolver(List<NotificationStrategy> notifications) {
        this.strategies = new EnumMap<>(NotificationChannel.class);
        notifications.forEach(notification -> this.strategies.put(notification.channel(), notification));
    }

    public NotificationStrategy resolve(NotificationChannel channel) {
        NotificationStrategy notificationStrategy = strategies.get(channel);
        if (notificationStrategy == null) {
            throw new UnsupportedNotificationChannelException(channel);
        }
        return notificationStrategy;
    }
}
