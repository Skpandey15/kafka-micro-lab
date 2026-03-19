package com.example.producer.dto;

public class EmployeeRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String designation;
    private double salary;
    private String phone;
    private String joiningDate;

    public String getFirstName()              { return firstName; }
    public void setFirstName(String v)        { this.firstName = v; }

    public String getLastName()               { return lastName; }
    public void setLastName(String v)         { this.lastName = v; }

    public String getEmail()                  { return email; }
    public void setEmail(String v)            { this.email = v; }

    public String getDepartment()             { return department; }
    public void setDepartment(String v)       { this.department = v; }

    public String getDesignation()            { return designation; }
    public void setDesignation(String v)      { this.designation = v; }

    public double getSalary()                 { return salary; }
    public void setSalary(double v)           { this.salary = v; }

    public String getPhone()                  { return phone; }
    public void setPhone(String v)            { this.phone = v; }

    public String getJoiningDate()            { return joiningDate; }
    public void setJoiningDate(String v)      { this.joiningDate = v; }
}
