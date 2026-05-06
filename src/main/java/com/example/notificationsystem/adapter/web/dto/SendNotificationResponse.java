package com.example.notificationsystem.adapter.web.dto;

public record SendNotificationResponse(int subscriberCount, int attemptedDeliveries,
                                       long successfulDeliveries, long failedDeliveries) {}
