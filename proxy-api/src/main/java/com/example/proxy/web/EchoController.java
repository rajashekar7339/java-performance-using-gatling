package com.example.proxy.web;

import com.example.proxy.config.ProxyProperties;
import com.example.proxy.model.EchoResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/echo")
public class EchoController {

    private static final int MAX_DELAY_MS = 5_000;

    private final ProxyProperties proxyProperties;

    public EchoController(ProxyProperties proxyProperties) {
        this.proxyProperties = proxyProperties;
    }

    @PostMapping
    public ResponseEntity<EchoResponse> echo(
            @RequestBody(required = false) Object payload,
            @RequestParam(name = "delayMs", required = false) Integer delayMs,
            @RequestHeader(name = "X-Request-Id", required = false) String requestId
    ) throws InterruptedException {
        int requestedDelay = delayMs != null ? delayMs : proxyProperties.defaultDelayMs();
        if (requestedDelay < 0 || requestedDelay > MAX_DELAY_MS) {
            return ResponseEntity.badRequest().build();
        }

        if (requestedDelay > 0) {
            Thread.sleep(requestedDelay);
        }

        String resolvedRequestId = requestId != null ? requestId : "generated-" + System.nanoTime();
        EchoResponse response = new EchoResponse(resolvedRequestId, payload, requestedDelay, Instant.now());
        return ResponseEntity.ok()
                .header("X-Request-Id", resolvedRequestId)
                .body(response);
    }
}
