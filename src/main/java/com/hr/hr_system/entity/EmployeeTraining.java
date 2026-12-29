package com.hr.hr_system.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EmployeeTraining {
    private Long id;
    private Long employeeId;
    private Long trainingId;
    private String result;
    private Integer score;
    private LocalDateTime createdAt;
    
    private String employeeName;
    private String trainingName;
    private String trainingDescription;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
}
