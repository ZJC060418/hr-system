package com.hr.hr_system.service;

import com.hr.hr_system.entity.EmployeeLevel;
import com.hr.hr_system.mapper.EmployeeLevelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeLevelService {
    
    @Autowired
    private EmployeeLevelMapper employeeLevelMapper;
    
    public List<EmployeeLevel> findAll() {
        return employeeLevelMapper.findAll();
    }
    
    public EmployeeLevel findById(Long id) {
        return employeeLevelMapper.findById(id);
    }
    
    public EmployeeLevel findByName(String name) {
        return employeeLevelMapper.findByName(name);
    }
    
    public void insert(EmployeeLevel level) {
        employeeLevelMapper.insert(level);
    }
    
    public void update(EmployeeLevel level) {
        employeeLevelMapper.update(level);
    }
    
    public void delete(Long id) {
        employeeLevelMapper.delete(id);
    }
}
