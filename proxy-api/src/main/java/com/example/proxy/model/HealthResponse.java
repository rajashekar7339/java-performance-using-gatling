package com.example.proxy.model;

import java.time.Instant;

public record HealthResponse(
        String status,
        Instant timestamp,
        long orderCount
) {
}
