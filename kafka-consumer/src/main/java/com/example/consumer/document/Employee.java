package com.example.consumer.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "employees")
public class Employee {

    @Id
    private String id;

    @Indexed(unique = true)
    private String employeeId;

    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String designation;
    private double salary;
    private String phone;
    private String joiningDate;

    /** ACTIVE | DELETED */
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String lastEventType;

    public String getId()                        { return id; }
    public void setId(String id)                 { this.id = id; }

    public String getEmployeeId()                { return employeeId; }
    public void setEmployeeId(String v)          { this.employeeId = v; }

    public String getFirstName()                 { return firstName; }
    public void setFirstName(String v)           { this.firstName = v; }

    public String getLastName()                  { return lastName; }
    public void setLastName(String v)            { this.lastName = v; }

    public String getEmail()                     { return email; }
    public void setEmail(String v)               { this.email = v; }

    public String getDepartment()                { return department; }
    public void setDepartment(String v)          { this.department = v; }

    public String getDesignation()               { return designation; }
    public void setDesignation(String v)         { this.designation = v; }

    public double getSalary()                    { return salary; }
    public void setSalary(double v)              { this.salary = v; }

    public String getPhone()                     { return phone; }
    public void setPhone(String v)               { this.phone = v; }

    public String getJoiningDate()               { return joiningDate; }
    public void setJoiningDate(String v)         { this.joiningDate = v; }

    public String getStatus()                    { return status; }
    public void setStatus(String v)              { this.status = v; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime v)    { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()          { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)    { this.updatedAt = v; }

    public String getLastEventType()             { return lastEventType; }
    public void setLastEventType(String v)       { this.lastEventType = v; }
}
