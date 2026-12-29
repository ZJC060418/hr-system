package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.entity.Group;
import com.hr.hr_system.mapper.GroupMapper;
import com.hr.hr_system.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private GroupMapper groupMapper;
    
    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Group>> getAll() {
        return ApiResponse.success(groupMapper.findAll());
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Group>> getByDepartment(@PathVariable Long departmentId) {
        return ApiResponse.success(groupMapper.findByDepartmentId(departmentId));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> create(@RequestBody Group group) {
        // 非管理员只能添加自己部门的小组
        if (!currentUserService.isAdmin()) {
            Employee emp = currentUserService.getCurrentEmployee();
            if (emp == null || emp.getDepartmentId() == null || !emp.getDepartmentId().equals(group.getDepartmentId())) {
                return ApiResponse.error("只能添加自己部门的小组");
            }
        }
        groupMapper.insert(group);
        return ApiResponse.success("小组创建成功", null);
    }
}
