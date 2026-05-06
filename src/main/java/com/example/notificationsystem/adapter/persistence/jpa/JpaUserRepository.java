package com.example.notificationsystem.adapter.persistence.jpa;

import com.example.notificationsystem.adapter.persistence.jpa.entity.UserEntity;
import com.example.notificationsystem.adapter.persistence.jpa.repository.UserJpaRepository;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.User;
import com.example.notificationsystem.application.port.UserRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("dev")
public class JpaUserRepository implements UserRepository {

    private final UserJpaRepository repository;

    public JpaUserRepository(UserJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<User> findBySubscribedCategory(Category category) {
        return repository.findActiveBySubscribedCategory(category.name()).stream()
                .map(this::toDomain)
                .toList();
    }

    private User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getSubscribedCategories().stream().map(Category::valueOf).toList(),
                entity.getNotificationChannels().stream().map(NotificationChannel::valueOf).toList()
        );
    }
}
