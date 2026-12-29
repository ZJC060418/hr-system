package com.hr.hr_system.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EmployeeSkill {
    private Long id;
    private Long employeeId;
    private Long skillId;
    private String proficiencyLevel;
    private LocalDate acquiredDate;
    private LocalDateTime createdAt;
    
    private String skillName;
    private String employeeName;
}
