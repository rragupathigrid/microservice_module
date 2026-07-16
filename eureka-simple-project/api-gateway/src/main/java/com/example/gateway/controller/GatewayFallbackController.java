package com.example.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class GatewayFallbackController {

    @RequestMapping("/candidate")
    public Mono<ResponseEntity<Map<String, Object>>> candidateFallback(
            ServerWebExchange exchange
    ) {
        return serviceUnavailable(
                "Candidate Service is temporarily unavailable",
                exchange
        );
    }

    @RequestMapping("/application")
    public Mono<ResponseEntity<Map<String, Object>>> applicationFallback(
            ServerWebExchange exchange
    ) {
        return serviceUnavailable(
                "Application Service is temporarily unavailable",
                exchange
        );
    }

    private Mono<ResponseEntity<Map<String, Object>>> serviceUnavailable(
            String message,
            ServerWebExchange exchange
    ) {
        Map<String, Object> body = new LinkedHashMap<>();

        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        body.put("error", HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase());
        body.put("message", message);
        body.put(
                "path",
                exchange.getRequest().getPath().value()
        );

        return Mono.just(
                ResponseEntity
                        .status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(body)
        );
    }
}