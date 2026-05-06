package com.example.notificationsystem.application.domain.model;

import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;

import java.util.List;
import java.util.Objects;

public record User(Long id, String name, String email, String phone, List<Category> subscribedCategories,
                   List<NotificationChannel> notificationChannels) {

    public User(Long id, String name, String email, String phone,
                List<Category> subscribedCategories, List<NotificationChannel> notificationChannels) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.name = Objects.requireNonNull(name, "name is required");
        this.email = Objects.requireNonNull(email, "email is required");
        this.phone = Objects.requireNonNull(phone, "phone is required");
        this.subscribedCategories = List.copyOf(subscribedCategories);
        this.notificationChannels = List.copyOf(notificationChannels);
    }

    public boolean isSubscribedTo(Category category) {
        return subscribedCategories.contains(category);
    }
}
