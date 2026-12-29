package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.EmployeeLevel;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmployeeLevelMapper {
    List<EmployeeLevel> findAll();
    EmployeeLevel findById(Long id);
    EmployeeLevel findByName(String name);
    void insert(EmployeeLevel level);
    void update(EmployeeLevel level);
    void delete(Long id);
}
