package com.hr.hr_system.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Salary {
    private Long id;
    private Long employeeId;
    private LocalDate salaryMonth;
    private BigDecimal baseSalary;
    private BigDecimal bonus;
    private BigDecimal deduction;
    private BigDecimal fine;
    private BigDecimal netSalary;
    private String status;
    private Long approverId;
    private LocalDateTime approveTime;
    private LocalDateTime paidTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private String employeeName;
    private String approverName;
}
