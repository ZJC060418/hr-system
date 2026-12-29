package com.hr.hr_system.service;

import com.hr.hr_system.entity.Department;
import com.hr.hr_system.mapper.DepartmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {
    
    @Autowired
    private DepartmentMapper departmentMapper;
    
    public List<Department> findAll() {
        return departmentMapper.findAll();
    }
    
    public Department findById(Long id) {
        return departmentMapper.findById(id);
    }
    
    public Department findByName(String name) {
        return departmentMapper.findByName(name);
    }
    
    public void insert(Department department) {
        departmentMapper.insert(department);
    }
    
    public void update(Department department) {
        departmentMapper.update(department);
    }
    
    public void delete(Long id) {
        departmentMapper.delete(id);
    }
}
