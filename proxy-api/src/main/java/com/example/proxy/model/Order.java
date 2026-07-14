package com.example.proxy.model;

import java.time.Instant;

public record Order(
        String id,
        String product,
        int quantity,
        Instant createdAt
) {
}
