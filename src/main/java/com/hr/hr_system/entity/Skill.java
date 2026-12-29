package com.hr.hr_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Skill {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
