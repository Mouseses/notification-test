package com.example.notificationsystem.adapter.persistence;

import com.example.notificationsystem.application.port.NotificationLogRepository;
import com.example.notificationsystem.application.domain.model.NotificationLog;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
@Profile("local")
public class InMemoryNotificationLogRepository implements NotificationLogRepository {

    private final List<NotificationLog> logs = new CopyOnWriteArrayList<>();

    @Override
    public void save(NotificationLog notificationLog) {
        logs.add(notificationLog);
    }

    @Override
    public List<NotificationLog> findAllNewestFirst(int page, int size) {
        return logs.stream()
                .sorted(Comparator.comparing(NotificationLog::timestamp).reversed())
                .skip((long) page * size)
                .limit(size)
                .toList();
    }
}
