package com.example.producer.controller;

import com.example.producer.dto.EmployeeRequest;
import com.example.producer.service.KafkaProducerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final KafkaProducerService producerService;

    public EmployeeController(KafkaProducerService producerService) {
        this.producerService = producerService;
    }

    /** Create a new employee — publishes CREATED event */
    @PostMapping
    public ResponseEntity<Map<String, String>> createEmployee(@RequestBody EmployeeRequest request) {
        String employeeId = UUID.randomUUID().toString();
        producerService.publishEmployeeEvent("CREATED", employeeId, request);
        return ResponseEntity.accepted().body(Map.of(
                "employeeId", employeeId,
                "status",     "CREATED event published",
                "topic",      "employee-events"
        ));
    }

    /** Update an existing employee — publishes UPDATED event */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateEmployee(
            @PathVariable String id,
            @RequestBody EmployeeRequest request) {
        producerService.publishEmployeeEvent("UPDATED", id, request);
        return ResponseEntity.accepted().body(Map.of(
                "employeeId", id,
                "status",     "UPDATED event published",
                "topic",      "employee-events"
        ));
    }

    /** Soft-delete an employee — publishes DELETED event */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEmployee(@PathVariable String id) {
        producerService.publishDeleteEvent(id);
        return ResponseEntity.accepted().body(Map.of(
                "employeeId", id,
                "status",     "DELETED event published",
                "topic",      "employee-events"
        ));
    }
}
