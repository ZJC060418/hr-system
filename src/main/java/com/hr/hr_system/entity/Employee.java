package com.hr.hr_system.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Employee {
    private Long id;
    private String employeeNo;
    private String name;
    private String gender;
    private String email;
    private String phone;
    private LocalDate hireDate;
    private Long levelId;
    private Long departmentId;
    private Long groupId;
    private String status;
    private LocalDate resignationDate;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private String levelName;
    private String departmentName;
    private String groupName;
}
