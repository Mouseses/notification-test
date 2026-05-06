package com.example.notificationsystem.application.exception;

import com.example.notificationsystem.application.domain.enums.NotificationChannel;

public class UnsupportedNotificationChannelException extends NotificationDomainException {

    public UnsupportedNotificationChannelException(NotificationChannel channel) {
        super("No strategy registered for notification channel: " + channel);
    }
}
