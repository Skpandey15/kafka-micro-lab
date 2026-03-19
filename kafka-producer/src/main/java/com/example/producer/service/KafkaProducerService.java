package com.example.producer.service;

import com.example.avro.EmployeeEvent;
import com.example.producer.dto.EmployeeRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, EmployeeEvent> kafkaTemplate;

    @Value("${kafka.topic.employee-events}")
    private String topic;

    public KafkaProducerService(KafkaTemplate<String, EmployeeEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public String publishEmployeeEvent(String eventType, String employeeId, EmployeeRequest req) {
        EmployeeEvent event = EmployeeEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType(eventType)
                .setTimestamp(Instant.now().toEpochMilli())
                .setEmployeeId(employeeId)
                .setFirstName(req.getFirstName())
                .setLastName(req.getLastName())
                .setEmail(req.getEmail())
                .setDepartment(req.getDepartment())
                .setDesignation(req.getDesignation())
                .setSalary(req.getSalary())
                .setPhone(req.getPhone())
                .setJoiningDate(req.getJoiningDate())
                .build();

        kafkaTemplate.send(topic, employeeId, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("[{}] EmployeeEvent published: id={} partition={} offset={}",
                                eventType, employeeId,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("[{}] Failed to publish EmployeeEvent: id={}", eventType, employeeId, ex);
                    }
                });

        return employeeId;
    }

    public void publishDeleteEvent(String employeeId) {
        EmployeeEvent event = EmployeeEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("DELETED")
                .setTimestamp(Instant.now().toEpochMilli())
                .setEmployeeId(employeeId)
                .setFirstName("").setLastName("").setEmail("")
                .setDepartment("").setDesignation("")
                .setSalary(0.0).setPhone(null).setJoiningDate("")
                .build();

        kafkaTemplate.send(topic, employeeId, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("[DELETED] EmployeeEvent published: id={}", employeeId);
                    } else {
                        log.error("[DELETED] Failed to publish EmployeeEvent: id={}", employeeId, ex);
                    }
                });
    }
}
