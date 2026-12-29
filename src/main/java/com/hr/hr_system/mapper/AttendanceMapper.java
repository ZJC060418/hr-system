package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AttendanceMapper {
    List<Attendance> findAll();
    List<Attendance> findByEmployeeId(Long employeeId);
    List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<Attendance> findByStatus(String status);
    List<Attendance> findByTypeId(Long typeId);
    Attendance findById(Long id);
    Attendance findByEmployeeIdAndDate(Long employeeId, LocalDate attendanceDate);
    void insert(Attendance attendance);
    void update(Attendance attendance);
    void delete(Long id);
    int countByEmployeeId(Long employeeId);
    int countByStatus(String status);
}
