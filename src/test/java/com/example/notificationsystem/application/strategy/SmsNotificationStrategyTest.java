package com.example.notificationsystem.application.strategy;

import com.example.notificationsystem.adapter.strategy.SmsNotificationStrategy;
import com.example.notificationsystem.application.exception.NotificationDeliveryException;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SmsNotificationStrategyTest {

    private final SmsNotificationStrategy strategy = new SmsNotificationStrategy();

    @Test
    void sendsSmsWhenExistPhoneNumber() {
        User user = user("+1555000");

        assertThatCode(() -> strategy.send(user, "Hello")).doesNotThrowAnyException();
    }

    @Test
    void failsWhenPhoneIsBlank() {
        User user = user(" ");

        assertThatThrownBy(() -> strategy.send(user, "Hello"))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasMessage("User does not have a phone number");
    }

    private User user(String phone) {
        return new User(1L, "Alice", "alice@example.com", phone, List.of(Category.SPORTS), List.of(NotificationChannel.SMS));
    }
}
