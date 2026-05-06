package com.example.notificationsystem.application.port;

import com.example.notificationsystem.application.domain.model.CategoryOption;

import java.util.List;

public interface CategoryRepository {

    List<CategoryOption> findAll();
}
