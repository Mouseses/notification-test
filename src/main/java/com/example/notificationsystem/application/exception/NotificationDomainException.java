package com.example.notificationsystem.application.exception;

public abstract class NotificationDomainException extends RuntimeException {

    protected NotificationDomainException(String message) {
        super(message);
    }
}
