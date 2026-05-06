package com.example.notificationsystem.application.controller;

import com.example.notificationsystem.adapter.web.dto.CategoryResponse;
import com.example.notificationsystem.adapter.web.dto.NotificationLogResponse;
import com.example.notificationsystem.adapter.web.dto.SendNotificationRequest;
import com.example.notificationsystem.adapter.web.dto.SendNotificationResponse;
import com.example.notificationsystem.application.port.CategoryRepository;
import com.example.notificationsystem.application.service.NotificationService;
import com.example.notificationsystem.application.domain.model.NotificationSummary;
import com.example.notificationsystem.application.domain.model.NotificationLog;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NotificationController {

    private final NotificationService notificationService;
    private final CategoryRepository categoryRepository;

    public NotificationController(NotificationService notificationService, CategoryRepository categoryRepository) {
        this.notificationService = notificationService;
        this.categoryRepository = categoryRepository;
    }

    @PostMapping("/notifications")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SendNotificationResponse send(@Valid @RequestBody SendNotificationRequest request) {
        NotificationSummary summary = notificationService.send(request.category(), request.message());
        return new SendNotificationResponse(summary.subscriberCount(), summary.attemptedDeliveries(),
                summary.successfulDeliveries(), summary.failedDeliveries());
    }

    @GetMapping("/logs")
    public List<NotificationLogResponse> logs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return notificationService.history(page, size).stream().map(this::toResponse).toList();
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return categoryRepository.findAll().stream().map(category ->
                        new CategoryResponse(category.code(), category.name())).toList();
    }

    private NotificationLogResponse toResponse(NotificationLog log) {
        return new NotificationLogResponse(log.requestId(), log.userId(), log.userName(),
                log.category(), log.channel(), log.message(), log.timestamp(), log.success(),
                log.failureReason());
    }
}
