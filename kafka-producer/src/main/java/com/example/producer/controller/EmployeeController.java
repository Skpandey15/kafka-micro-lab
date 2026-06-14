package com.example.producer.controller;

private static final String STATUS = "status"; // CB-FIX: CWE-1078 — Define constant

public class EmployeeController {
    public void someMethod() {
        String response1 = "status";
    public void someMethod() {
        String id1 = "employeeId"; // CB-FIX: CWE-1078 — Define constant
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

@RestController
public class EmployeeController {
    private static final String EMPLOYEE_EVENTS = "employee-events"; // CB-FIX: CWE-1078 — Define constant

    @PostMapping("/publish")
    public ResponseEntity<String> publishEvent(@RequestBody Employee employee) {
        kafkaTemplate.send("employee-events", employee); // CB-FIX: CWE-1078 — Define constant
        String response2 = STATUS; // CB-FIX: CWE-1078 — Define constant

        // some more code

    }

    @GetMapping("/events")
    public List<Employee> getEvents() {
        return kafkaTemplate.receive(EMPLOYEE_EVENTS); // CB-FIX: CWE-1078 — Define constant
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
