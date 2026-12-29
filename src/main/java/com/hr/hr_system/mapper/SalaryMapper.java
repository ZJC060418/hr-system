package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Salary;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SalaryMapper {
    List<Salary> findAll();
    List<Salary> findByEmployeeId(Long employeeId);
    List<Salary> findByMonth(LocalDate salaryMonth);
    List<Salary> findByStatus(String status);
    Salary findById(Long id);
    Salary findByEmployeeIdAndMonth(Long employeeId, LocalDate salaryMonth);
    void insert(Salary salary);
    void update(Salary salary);
    void delete(Long id);
    int countByStatus(String status);
}
