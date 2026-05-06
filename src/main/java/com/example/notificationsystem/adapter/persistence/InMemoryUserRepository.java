package com.example.notificationsystem.adapter.persistence;

import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.port.UserRepository;
import com.example.notificationsystem.config.UserProperties;
import com.example.notificationsystem.application.domain.model.User;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("local")
public class InMemoryUserRepository implements UserRepository {

    private final List<User> users;

    public InMemoryUserRepository(UserProperties properties) {
        this.users = properties.users().stream()
                .map(c -> new User(c.id(), c.name(), c.email(), c.phone(), c.subscribedCategories(), c.notificationChannels()))
                .toList();
    }

    @Override
    public List<User> findBySubscribedCategory(Category category) {
        return users.stream()
                .filter(user -> user.isSubscribedTo(category))
                .toList();
    }
}
