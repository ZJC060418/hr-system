package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.EmployeeSkill;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmployeeSkillMapper {
    List<EmployeeSkill> findAll();
    List<EmployeeSkill> findByEmployeeId(Long employeeId);
    List<EmployeeSkill> findBySkillId(Long skillId);
    EmployeeSkill findById(Long id);
    void insert(EmployeeSkill employeeSkill);
    void update(EmployeeSkill employeeSkill);
    void delete(Long id);
    void deleteByEmployeeId(Long employeeId);
}
