package com.example.proxy.model;

import java.time.Instant;

public record EchoResponse(
        String requestId,
        Object payload,
        int delayMs,
        Instant receivedAt
) {
}
