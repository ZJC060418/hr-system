package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.AttendanceType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AttendanceTypeMapper {
    List<AttendanceType> findAll();
    AttendanceType findById(Long id);
    AttendanceType findByName(String name);
    void insert(AttendanceType attendanceType);
    void update(AttendanceType attendanceType);
    void delete(Long id);
}
