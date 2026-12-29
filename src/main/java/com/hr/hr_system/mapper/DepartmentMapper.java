package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Department;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DepartmentMapper {
    List<Department> findAll();
    Department findById(Long id);
    Department findByName(String name);
    void insert(Department department);
    void update(Department department);
    void delete(Long id);
}
