package com.example.notificationsystem.application.domain.model;

import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;

import java.time.Instant;

public record NotificationLog(String requestId, Long userId, String userName, Category category,
                              NotificationChannel channel, String message, Instant timestamp,
                              boolean success, String failureReason) {}
