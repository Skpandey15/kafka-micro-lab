package com.example.consumer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Legacy endpoint — kept for health checks.
 * Employee data is now at /api/employees
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "Consumer is running",
                "info",   "Employee data available at /api/employees"
        ));
    }
}
