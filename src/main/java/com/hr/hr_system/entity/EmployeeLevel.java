package com.hr.hr_system.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EmployeeLevel {
    private Long id;
    private String name;
    private BigDecimal baseSalary;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
