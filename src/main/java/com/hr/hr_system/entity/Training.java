package com.hr.hr_system.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Training {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
