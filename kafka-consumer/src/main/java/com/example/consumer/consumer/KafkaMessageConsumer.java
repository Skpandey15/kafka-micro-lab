package com.example.consumer.consumer;

import com.example.avro.EmployeeEvent;
import com.example.consumer.document.Employee;
import com.example.consumer.repository.EmployeeRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class KafkaMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaMessageConsumer.class);

    private final EmployeeRepository employeeRepository;

    public KafkaMessageConsumer(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @KafkaListener(topics = "${kafka.topic.employee-events}", groupId = "employee-consumer-group")
    public void consume(ConsumerRecord<String, EmployeeEvent> record, Acknowledgment ack) {
        EmployeeEvent event = record.value();
        log.info("Received EmployeeEvent: type={} employeeId={} partition={} offset={}",
                event.getEventType(), event.getEmployeeId(),
                record.partition(), record.offset());
        try {
            switch (event.getEventType()) {
                case "CREATED" -> handleCreated(event);
                case "UPDATED" -> handleUpdated(event);
                case "DELETED" -> handleDeleted(event);
                default        -> log.warn("Unknown event type: {}", event.getEventType());
            }
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process EmployeeEvent: type={} id={}", event.getEventType(), event.getEmployeeId(), e);
            // In production: route to Dead Letter Queue instead of rethrowing
            throw e;
        }
    }

    private void handleCreated(EmployeeEvent event) {
        Employee emp = new Employee();
        mapEventToEmployee(emp, event);
        emp.setStatus("ACTIVE");
        emp.setCreatedAt(LocalDateTime.now());
        emp.setUpdatedAt(LocalDateTime.now());
        emp.setLastEventType("CREATED");
        employeeRepository.save(emp);
        log.info("Employee created in MongoDB: id={}", event.getEmployeeId());
    }

    private void handleUpdated(EmployeeEvent event) {
        employeeRepository.findByEmployeeId(event.getEmployeeId())
                .ifPresentOrElse(emp -> {
                    mapEventToEmployee(emp, event);
                    emp.setStatus("ACTIVE");
                    emp.setUpdatedAt(LocalDateTime.now());
                    emp.setLastEventType("UPDATED");
                    employeeRepository.save(emp);
                    log.info("Employee updated in MongoDB: id={}", event.getEmployeeId());
                }, () -> log.warn("UPDATED event received but employee not found: id={}", event.getEmployeeId()));
    }

    private void handleDeleted(EmployeeEvent event) {
        employeeRepository.findByEmployeeId(event.getEmployeeId())
                .ifPresentOrElse(emp -> {
                    emp.setStatus("DELETED");
                    emp.setUpdatedAt(LocalDateTime.now());
                    emp.setLastEventType("DELETED");
                    employeeRepository.save(emp);
                    log.info("Employee soft-deleted in MongoDB: id={}", event.getEmployeeId());
                }, () -> log.warn("DELETED event received but employee not found: id={}", event.getEmployeeId()));
    }

    private void mapEventToEmployee(Employee emp, EmployeeEvent event) {
        emp.setEmployeeId(event.getEmployeeId());
        emp.setFirstName(event.getFirstName());
        emp.setLastName(event.getLastName());
        emp.setEmail(event.getEmail());
        emp.setDepartment(event.getDepartment());
        emp.setDesignation(event.getDesignation());
        emp.setSalary(event.getSalary());
        emp.setPhone(event.getPhone());
        emp.setJoiningDate(event.getJoiningDate());
    }
}
