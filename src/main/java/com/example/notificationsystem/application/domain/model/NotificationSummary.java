package com.example.notificationsystem.application.domain.model;

public record NotificationSummary(int subscriberCount, int attemptedDeliveries,
                                  long successfulDeliveries, long failedDeliveries) { }
