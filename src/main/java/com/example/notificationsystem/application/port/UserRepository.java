package com.example.notificationsystem.application.port;

import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.model.User;

import java.util.List;

public interface UserRepository {

    List<User> findBySubscribedCategory(Category category);
}
