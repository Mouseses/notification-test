package com.example.notificationsystem.application.strategy;

import com.example.notificationsystem.adapter.strategy.EmailNotificationStrategy;
import com.example.notificationsystem.application.exception.NotificationDeliveryException;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailNotificationStrategyTest {

    private final EmailNotificationStrategy strategy = new EmailNotificationStrategy();

    @Test
    void sendsEmailWhenIsValidAddress() {
        User user = user("alice@example.com");

        assertThatCode(() -> strategy.send(user, "Hello")).doesNotThrowAnyException();
    }

    @Test
    void failsWhenEmailIsInvalid() {
        User user = user("invalid-email");

        assertThatThrownBy(() -> strategy.send(user, "Hello"))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasMessage("User does not have a valid email address");
    }

    private User user(String email) {
        return new User(1L, "Alice", email, "+1555000", List.of(Category.SPORTS), List.of(NotificationChannel.EMAIL));
    }
}
