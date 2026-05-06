package com.example.notificationsystem.adapter.persistence;

import com.example.notificationsystem.application.domain.model.CategoryOption;
import com.example.notificationsystem.application.port.CategoryRepository;
import com.example.notificationsystem.config.UserProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("local")
public class InMemoryCategoryRepository implements CategoryRepository {

    private final UserProperties properties;

    public InMemoryCategoryRepository(UserProperties properties) {
        this.properties = properties;
    }

    @Override
    public List<CategoryOption> findAll() {
        return properties.users().stream()
                .flatMap(user -> user.subscribedCategories().stream())
                .distinct()
                .sorted()
                .map(category -> new CategoryOption(category.name(), displayName(category.name())))
                .toList();
    }

    private String displayName(String code) {
        String normalized = code.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
    }
}
