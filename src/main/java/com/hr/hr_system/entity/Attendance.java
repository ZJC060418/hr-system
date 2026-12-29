package com.hr.hr_system.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class Attendance {
    private Long id;
    private Long employeeId;
    private LocalDate attendanceDate;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Long typeId;
    private String status;
    private String leaveReason;
    private Long approverId;
    private LocalDateTime approveTime;
    private Integer lateMinutes;
    private Boolean isAbsent;
    private BigDecimal fineAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private String employeeName;
    private String typeName;
    private String approverName;
}
