package com.hr.hr_system.service;

import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.entity.User;
import com.hr.hr_system.mapper.EmployeeMapper;
import com.hr.hr_system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CurrentUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    public Employee getCurrentEmployee() {
        String username = getCurrentUsername();
        if (username == null) return null;
        User user = userMapper.findByUsername(username);
        if (user == null || user.getEmployeeId() == null) return null;
        return employeeMapper.findById(user.getEmployeeId());
    }

    public String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        return auth.getName();
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    public boolean isManager() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
    }

    public boolean isTeamLeader() {
        Employee emp = getCurrentEmployee();
        return emp != null && emp.getLevelId() != null && emp.getLevelId() == 3;
    }

    public List<Employee> filterEmployees(List<Employee> allEmployees) {
        if (isAdmin()) return allEmployees;
        Employee current = getCurrentEmployee();
        if (current == null) return Collections.emptyList();

        // 部门经理看本部门
        if (isManager()) {
            return allEmployees.stream()
                    .filter(e -> current.getDepartmentId().equals(e.getDepartmentId()))
                    .collect(Collectors.toList());
        }
        // 组长看本组
        if (current.getLevelId() != null && current.getLevelId() == 3) {
            return allEmployees.stream()
                    .filter(e -> current.getGroupId() != null && current.getGroupId().equals(e.getGroupId()))
                    .collect(Collectors.toList());
        }
        // 普通员工只看自己
        return allEmployees.stream()
                .filter(e -> e.getId().equals(current.getId()))
                .collect(Collectors.toList());
    }
}
