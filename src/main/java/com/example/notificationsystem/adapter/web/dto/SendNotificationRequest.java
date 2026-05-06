package com.example.notificationsystem.adapter.web.dto;

import com.example.notificationsystem.application.domain.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SendNotificationRequest(
        @NotNull(message = "Category is required")
        Category category,

        @NotBlank(message = "Message must not be empty")
        String message
) {}
