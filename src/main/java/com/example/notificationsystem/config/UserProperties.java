package com.example.notificationsystem.config;

import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record UserProperties(List<UserConfig> users) {

    public record UserConfig(Long id, String name, String email, String phone,
            List<Category> subscribedCategories, List<NotificationChannel> notificationChannels) {}
}
