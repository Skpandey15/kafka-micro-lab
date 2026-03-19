package com.example.consumer.repository;

import com.example.consumer.document.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends MongoRepository<Employee, String> {

    Optional<Employee> findByEmployeeId(String employeeId);

    List<Employee> findByStatus(String status);

    List<Employee> findByDepartment(String department);
}
