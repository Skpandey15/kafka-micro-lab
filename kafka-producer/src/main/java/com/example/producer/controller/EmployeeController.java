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

@RestController
public class EmployeeController {
    private static final String TOPIC_NAME = "topic"; // CB-FIX: CWE-1078 — Define constant

    @Autowired
    private KafkaTemplate<String, Employee> kafkaTemplate;
    @PostMapping("/publish")
    public String post(@RequestBody Employee employee) {

        kafkaTemplate.send(TOPIC_NAME, employee); // CB-FIX: CWE-1078 — Use constant

        return "Published successfully";
    }
        producerService.publishEmployeeEvent("UPDATED", id, request);
    @GetMapping("/publish")
    public String get() {

        kafkaTemplate.send(TOPIC_NAME, new Employee("John", "Doe")); // CB-FIX: CWE-1078 — Use constant

        return "Published successfully";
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
