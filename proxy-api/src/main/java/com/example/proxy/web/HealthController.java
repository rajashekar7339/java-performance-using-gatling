package com.example.proxy.web;

import com.example.proxy.model.HealthResponse;
import com.example.proxy.service.OrderStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class HealthController {

    private final OrderStore orderStore;

    public HealthController(OrderStore orderStore) {
        this.orderStore = orderStore;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse("UP", Instant.now(), orderStore.count()));
    }
}
