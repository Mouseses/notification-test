package com.example.notificationsystem.application.service;

import com.example.notificationsystem.adapter.strategy.EmailNotificationStrategy;
import com.example.notificationsystem.adapter.strategy.PushNotificationStrategy;
import com.example.notificationsystem.adapter.strategy.SmsNotificationStrategy;
import com.example.notificationsystem.application.domain.model.*;
import com.example.notificationsystem.application.port.NotificationLogRepository;
import com.example.notificationsystem.application.port.NotificationStrategy;
import com.example.notificationsystem.application.port.UserRepository;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationServiceTest {

    private final CapturingLogRepository logRepository = new CapturingLogRepository();
    private final Clock clock = Clock.fixed(Instant.parse("2026-05-04T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void sendsNotificationsToSubscribedUsers() {
        User user = new User(1L, "Alice", "alice@example.com", "+1555000",
                List.of(Category.SPORTS), List.of(NotificationChannel.EMAIL, NotificationChannel.SMS));

        NotificationService service = service(List.of(user), defaultStrategies());

        NotificationSummary summary = service.send(Category.SPORTS, "Final score update");

        assertThat(summary.subscriberCount()).isEqualTo(1);
        assertThat(summary.attemptedDeliveries()).isEqualTo(2);
        assertThat(summary.successfulDeliveries()).isEqualTo(2);
        assertThat(logRepository.logs).hasSize(2);
        assertThat(logRepository.logs).extracting(NotificationLog::channel)
                .containsExactlyInAnyOrder(NotificationChannel.EMAIL, NotificationChannel.SMS);
    }

    @Test
    void noLogsWhenThereAreNoSubscribers() {
        NotificationService service = service(List.of(), defaultStrategies());

        NotificationSummary summary = service.send(Category.MOVIES, "Premiere tonight");

        assertThat(summary.subscriberCount()).isZero();
        assertThat(summary.attemptedDeliveries()).isZero();
        assertThat(logRepository.logs).isEmpty();
    }

    @Test
    void recordsFailuresWithoutStoppingOtherChannels() {
        User user = new User(2L, "Bob", "invalid-email", "+1555001",
                List.of(Category.FINANCE), List.of(NotificationChannel.EMAIL, NotificationChannel.PUSH));

        NotificationService service = service(List.of(user), defaultStrategies());

        NotificationSummary summary = service.send(Category.FINANCE, "Market alert");

        assertThat(summary.attemptedDeliveries()).isEqualTo(2);
        assertThat(summary.successfulDeliveries()).isEqualTo(1);
        assertThat(summary.failedDeliveries()).isEqualTo(1);
        assertThat(logRepository.logs).filteredOn(log -> !log.success())
                .singleElement().satisfies(log -> {
                    assertThat(log.channel()).isEqualTo(NotificationChannel.EMAIL);
                    assertThat(log.failureReason()).isEqualTo("User does not have a valid email address");
                });
    }

    @Test
    void filtersUsersByRequestedCategory() {
        User sportsUser = new User(1L, "Alice", "alice@example.com", "+1555000",
                List.of(Category.SPORTS), List.of(NotificationChannel.EMAIL));

        User movieUser = new User(2L, "David", "david@example.com", "+1555001",
                List.of(Category.MOVIES), List.of(NotificationChannel.EMAIL));

        NotificationService service = service(List.of(sportsUser, movieUser), defaultStrategies());

        NotificationSummary summary = service.send(Category.MOVIES, "New trailer");

        assertThat(summary.subscriberCount()).isEqualTo(1);
        assertThat(logRepository.logs).singleElement().extracting(NotificationLog::userId).isEqualTo(2L);
    }

    private NotificationService service(List<User> users, List<NotificationStrategy> strategies) {
        UserRepository userRepository = category -> users.stream().filter(user -> user.isSubscribedTo(category)).toList();
        return new NotificationService(userRepository, logRepository,
                new NotificationStrategyResolver(strategies), clock);
    }

    private List<NotificationStrategy> defaultStrategies() {
        return List.of(new EmailNotificationStrategy(), new SmsNotificationStrategy(), new PushNotificationStrategy());
    }

    private static class CapturingLogRepository implements NotificationLogRepository {

        private final List<NotificationLog> logs = new ArrayList<>();

        @Override
        public void save(NotificationLog notificationLog) {
            logs.add(notificationLog);
        }

        @Override
        public List<NotificationLog> findAllNewestFirst(int page, int size) {
            return logs.reversed();
        }
    }
}
