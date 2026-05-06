package com.example.notificationsystem.application.service;

import org.slf4j.MDC;

public final class RequestContext {

    public static final String REQUEST_ID = "requestId";

    private RequestContext() {}

    public static String getRequestId() {
        return MDC.get(REQUEST_ID);
    }
}
