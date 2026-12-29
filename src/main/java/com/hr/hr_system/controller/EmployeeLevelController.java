package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.EmployeeLevel;
import com.hr.hr_system.service.EmployeeLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/levels")
public class EmployeeLevelController {
    
    @Autowired
    private EmployeeLevelService employeeLevelService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<List<EmployeeLevel>> getAll() {
        return ApiResponse.success(employeeLevelService.findAll());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<EmployeeLevel> getById(@PathVariable Long id) {
        return ApiResponse.success(employeeLevelService.findById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> create(@RequestBody EmployeeLevel level) {
        employeeLevelService.insert(level);
        return ApiResponse.success("创建成功", null);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody EmployeeLevel level) {
        level.setId(id);
        employeeLevelService.update(level);
        return ApiResponse.success("更新成功", null);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        employeeLevelService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
