package com.example.notificationsystem.application.service;

import com.example.notificationsystem.application.domain.model.*;
import com.example.notificationsystem.application.port.NotificationLogRepository;
import com.example.notificationsystem.application.port.NotificationStrategy;
import com.example.notificationsystem.application.port.UserRepository;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;

@Service
public class NotificationService {

    private final UserRepository userRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final NotificationStrategyResolver strategyResolver;
    private final Clock clock;

    public NotificationService(UserRepository userRepository, NotificationLogRepository notificationLogRepository, NotificationStrategyResolver strategyResolver, Clock clock) {
        this.userRepository = userRepository;
        this.notificationLogRepository = notificationLogRepository;
        this.strategyResolver = strategyResolver;
        this.clock = clock;
    }

    public NotificationSummary send(Category category, String message) {
        String requestId = RequestContext.getRequestId();
        List<User> subscribers = userRepository.findBySubscribedCategory(category);
        List<Callable<NotificationLog>> notifications = new ArrayList<>();

        for (User user : subscribers) {
            for (NotificationChannel channel : user.notificationChannels()) {
                notifications.add(() -> sendToChannel(requestId, user, category, channel, message));
            }
        }

        List<NotificationLog> notificationLogs = execute(notifications);
        notificationLogs.forEach(notificationLogRepository::save);

        long successCount = notificationLogs.stream().filter(NotificationLog::success).count();
        return new NotificationSummary(subscribers.size(), notificationLogs.size(), successCount, notificationLogs.size() - successCount);
    }

    public List<NotificationLog> history(int page, int size) {
        return notificationLogRepository.findAllNewestFirst(page, size);
    }

    private NotificationLog sendToChannel(String requestId, User user, Category category, NotificationChannel channel, String message) {
        Instant timestamp = Instant.now(clock);
        try {
            NotificationStrategy notification = strategyResolver.resolve(channel);
            notification.send(user, message);
            return new NotificationLog(requestId, user.id(), user.name(), category, channel, message, timestamp, true, null);
        } catch (RuntimeException exception) {
            return new NotificationLog(requestId, user.id(), user.name(), category, channel, message, timestamp, false, exception.getMessage());
        }
    }

    private List<NotificationLog> execute(List<Callable<NotificationLog>> tasks) {
        if (tasks.isEmpty()) {
            return List.of();
        }

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            return executor.invokeAll(tasks).stream()
                    .map(notificationLog -> {
                        try {
                            return notificationLog.get();
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException("Notification sending was interrupted", exception);
                        } catch (ExecutionException exception) {
                            throw new IllegalStateException("Unexpected notification task failure", exception);
                        }
                    }).toList();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Notification sending was interrupted", exception);
        }
    }
}
