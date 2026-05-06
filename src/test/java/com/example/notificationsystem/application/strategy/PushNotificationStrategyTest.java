package com.example.notificationsystem.application.strategy;

import com.example.notificationsystem.adapter.strategy.PushNotificationStrategy;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;

class PushNotificationStrategyTest {

    private final PushNotificationStrategy strategy = new PushNotificationStrategy();

    @Test
    void sendsPushNotification() {
        User user = new User(1L, "Alice", "alice@example.com", "+1555000", List.of(Category.SPORTS), List.of(NotificationChannel.PUSH));

        assertThatCode(() -> strategy.send(user, "Hello")).doesNotThrowAnyException();
    }
}
