package com.hr.hr_system.service;

import com.hr.hr_system.entity.AttendanceType;
import com.hr.hr_system.mapper.AttendanceTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttendanceTypeService {
    
    @Autowired
    private AttendanceTypeMapper attendanceTypeMapper;
    
    public List<AttendanceType> findAll() {
        return attendanceTypeMapper.findAll();
    }
    
    public AttendanceType findById(Long id) {
        return attendanceTypeMapper.findById(id);
    }
    
    public void insert(AttendanceType attendanceType) {
        attendanceTypeMapper.insert(attendanceType);
    }
    
    public void update(AttendanceType attendanceType) {
        attendanceTypeMapper.update(attendanceType);
    }
    
    public void delete(Long id) {
        attendanceTypeMapper.delete(id);
    }
}
