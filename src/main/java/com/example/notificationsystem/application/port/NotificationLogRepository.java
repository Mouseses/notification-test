package com.example.notificationsystem.application.port;

import com.example.notificationsystem.application.domain.model.NotificationLog;

import java.util.List;

public interface NotificationLogRepository {

    void save(NotificationLog notificationLog);

    List<NotificationLog> findAllNewestFirst(int page, int size);
}
