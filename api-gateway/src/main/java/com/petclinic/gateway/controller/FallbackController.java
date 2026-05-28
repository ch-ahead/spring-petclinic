package com.petclinic.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/owners")
    public ResponseEntity<Map<String, String>> ownersFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "message", "Owners service is currently unavailable",
                    "service", "owners",
                    "status", "circuit_breaker_open"
                ));
    }

    @GetMapping("/vets")
    public ResponseEntity<Map<String, String>> vetsFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "message", "Vets service is currently unavailable",
                    "service", "vets",
                    "status", "circuit_breaker_open"
                ));
    }

    @GetMapping("/visits")
    public ResponseEntity<Map<String, String>> visitsFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "message", "Visits service is currently unavailable",
                    "service", "visits",
                    "status", "circuit_breaker_open"
                ));
    }
}