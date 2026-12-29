package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.AttendanceType;
import com.hr.hr_system.service.AttendanceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance/types")
public class AttendanceTypeController {
    
    @Autowired
    private AttendanceTypeService attendanceTypeService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<List<AttendanceType>> getAll() {
        return ApiResponse.success(attendanceTypeService.findAll());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<AttendanceType> getById(@PathVariable Long id) {
        return ApiResponse.success(attendanceTypeService.findById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> create(@RequestBody AttendanceType attendanceType) {
        attendanceTypeService.insert(attendanceType);
        return ApiResponse.success("创建成功", null);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody AttendanceType attendanceType) {
        attendanceType.setId(id);
        attendanceTypeService.update(attendanceType);
        return ApiResponse.success("更新成功", null);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        attendanceTypeService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
