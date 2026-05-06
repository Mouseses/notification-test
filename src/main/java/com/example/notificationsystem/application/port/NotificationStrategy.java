package com.example.notificationsystem.application.port;

import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;

public interface NotificationStrategy {

    NotificationChannel channel();

    void send(User user, String message);
}
