package com.careerhub.exception;

import org.springframework.http.HttpStatusCode;

public class GeminiApiException extends RuntimeException {
    private final HttpStatusCode statusCode;

    public GeminiApiException(HttpStatusCode statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public HttpStatusCode getStatusCode() {
        return statusCode;
    }
}
