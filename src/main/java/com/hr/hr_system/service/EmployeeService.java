package com.hr.hr_system.service;

import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmployeeService {
    
    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private CurrentUserService currentUserService;

    private List<Employee> filterByPermission(List<Employee> employees) {
        return currentUserService.filterEmployees(employees);
    }
    
    public List<Employee> findAll() {
        return filterByPermission(employeeMapper.findAll());
    }
    
    public List<Employee> findByStatus(String status) {
        return filterByPermission(employeeMapper.findByStatus(status));
    }
    
    public List<Employee> findByDepartmentId(Long departmentId) {
        return filterByPermission(employeeMapper.findByDepartmentId(departmentId));
    }
    
    public List<Employee> findByLevelId(Long levelId) {
        return filterByPermission(employeeMapper.findByLevelId(levelId));
    }

    public List<Employee> findByGroupId(Long groupId) {
        return filterByPermission(employeeMapper.findByGroupId(groupId));
    }

    public List<Employee> searchByName(String name) {
        return filterByPermission(employeeMapper.searchByName(name));
    }

    public List<Employee> searchWithFilters(String name, Long departmentId, Long levelId) {
        List<Employee> all = employeeMapper.findAll();
        if (name != null && !name.isEmpty()) {
            all = all.stream().filter(e -> e.getName().contains(name)).collect(Collectors.toList());
        }
        if (departmentId != null) {
            all = all.stream().filter(e -> departmentId.equals(e.getDepartmentId())).collect(Collectors.toList());
        }
        if (levelId != null) {
            all = all.stream().filter(e -> levelId.equals(e.getLevelId())).collect(Collectors.toList());
        }
        return filterByPermission(all);
    }

    public Employee findById(Long id) {
        return employeeMapper.findById(id);
    }
    
    public Employee findByEmployeeNo(String employeeNo) {
        return employeeMapper.findByEmployeeNo(employeeNo);
    }
    
    public void insert(Employee employee) {
        Employee current = currentUserService.getCurrentEmployee();
        if (current == null) throw new RuntimeException("无法获取当前用户");
        
        Long levelId = current.getLevelId();
        
        // 试用员工(1)和普通员工(2)不能添加
        if (levelId == null || levelId == 1 || levelId == 2) {
            throw new RuntimeException("无权限添加员工");
        }
        // 组长(3)只能添加本组员工
        if (levelId == 3) {
            if (current.getGroupId() == null || !current.getGroupId().equals(employee.getGroupId())) {
                throw new RuntimeException("组长只能添加本组员工");
            }
        }
        // 部门经理(4)只能添加本部门员工
        if (levelId == 4) {
            if (current.getDepartmentId() == null || !current.getDepartmentId().equals(employee.getDepartmentId())) {
                throw new RuntimeException("部门经理只能添加本部门员工");
            }
        }
        // 总经理(5)可任意添加
        
        employee.setStatus("ACTIVE");
        employeeMapper.insert(employee);
    }
    
    public void update(Employee employee) {
        employeeMapper.update(employee);
    }
    
    public void resign(Long id) {
        Employee employee = employeeMapper.findById(id);
        if (employee != null) {
            employee.setStatus("RESIGNED");
            employee.setResignationDate(LocalDate.now());
            employeeMapper.update(employee);
        }
    }
    
    public void delete(Long id) {
        employeeMapper.delete(id);
    }
    
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<Employee> all = employeeMapper.findAll();
        stats.put("totalCount", all.size());
        stats.put("activeCount", all.stream().filter(e -> "ACTIVE".equals(e.getStatus())).count());
        stats.put("resignedCount", all.stream().filter(e -> "RESIGNED".equals(e.getStatus())).count());
        return stats;
    }
}
