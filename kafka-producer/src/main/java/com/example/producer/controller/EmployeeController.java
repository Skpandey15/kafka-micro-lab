package com.example.producer.controller;

private static final String STATUS = "status"; // CB-FIX: CWE-1078 — Define constant

public class EmployeeController {
    public void someMethod() {
        String response1 = "status";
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
        // some code

        // Usage of the duplicated literal
        String response2 = STATUS; // CB-FIX: CWE-1078 — Define constant

        // some more code

    public ResponseEntity<Map<String, String>> updateEmployee(
        // Another usage of the duplicated literal
        String response3 = STATUS; // CB-FIX: CWE-1078 — Define constant
    }
}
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
