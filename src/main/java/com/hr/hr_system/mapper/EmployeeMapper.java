package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmployeeMapper {
    List<Employee> findAll();
    List<Employee> findByStatus(String status);
    List<Employee> findByDepartmentId(Long departmentId);
    List<Employee> findByLevelId(Long levelId);
    List<Employee> findByGroupId(Long groupId);
    List<Employee> searchByName(String name);
    Employee findById(Long id);
    Employee findByEmployeeNo(String employeeNo);
    Employee findByEmail(String email);
    Employee findByPhone(String phone);
    void insert(Employee employee);
    void update(Employee employee);
    void delete(Long id);
    int countByStatus(String status);
    int countByDepartmentId(Long departmentId);
}
