package com.example.producer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Legacy endpoint — kept for health checks.
 * Employee operations have moved to /api/employees
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "Producer is running",
                "info",   "Use /api/employees for employee domain events"
        ));
    }
}
