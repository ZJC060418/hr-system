package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Employee>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long levelId) {
        if (name != null || departmentId != null || levelId != null) {
            return ApiResponse.success(employeeService.searchWithFilters(name, departmentId, levelId));
        }
        return ApiResponse.success(employeeService.findAll());
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Employee>> searchByName(@RequestParam String name) {
        return ApiResponse.success(employeeService.searchByName(name));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Employee>> getByStatus(@PathVariable String status) {
        return ApiResponse.success(employeeService.findByStatus(status));
    }
    
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Employee>> getByDepartment(@PathVariable Long departmentId) {
        return ApiResponse.success(employeeService.findByDepartmentId(departmentId));
    }
    
    @GetMapping("/group/{groupId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Employee>> getByGroup(@PathVariable Long groupId) {
        return ApiResponse.success(employeeService.findByGroupId(groupId));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Employee> getById(@PathVariable Long id) {
        return ApiResponse.success(employeeService.findById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Void> create(@RequestBody Employee employee) {
        employeeService.insert(employee);
        return ApiResponse.success("创建成功", null);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Employee employee) {
        employee.setId(id);
        employeeService.update(employee);
        return ApiResponse.success("更新成功", null);
    }
    
    @PutMapping("/{id}/resign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> resign(@PathVariable Long id) {
        employeeService.resign(id);
        return ApiResponse.success("离职成功", null);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Map<String, Object>> getStatistics() {
        return ApiResponse.success(employeeService.getStatistics());
    }
}
