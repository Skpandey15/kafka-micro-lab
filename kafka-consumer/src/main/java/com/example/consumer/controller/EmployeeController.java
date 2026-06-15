package com.example.consumer.controller;

import com.example.consumer.document.Employee;
import com.example.consumer.repository.EmployeeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /** Get all active employees */
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeRepository.findByStatus("ACTIVE"));
    }

    /** Get a single employee by employeeId */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable String id) {
        return employeeRepository.findByEmployeeId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Get employees by department */
    @GetMapping("/department/{dept}")
    public ResponseEntity<List<Employee>> getByDepartment(@PathVariable String dept) {
@GetMapping("/all")
@PreAuthorize("hasRole('ADMIN')") // CB-FIX: CWE-284 — Implement Access Control
public List<Employee> getAllEmployees() {
    return employeeService.getAllEmployees();
}
    @GetMapping("/all")
    public ResponseEntity<List<Employee>> getAllIncludingDeleted() {
        return ResponseEntity.ok(employeeRepository.findAll());
    }
}
