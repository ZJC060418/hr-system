package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.EmployeeTraining;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmployeeTrainingMapper {
    List<EmployeeTraining> findAll();
    List<EmployeeTraining> findByEmployeeId(Long employeeId);
    List<EmployeeTraining> findByTrainingId(Long trainingId);
    EmployeeTraining findById(Long id);
    void insert(EmployeeTraining employeeTraining);
    void update(EmployeeTraining employeeTraining);
    void delete(Long id);
}
