package com.hr.hr_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Group {
    private Long id;
    private String name;
    private Long departmentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private String departmentName;
}
