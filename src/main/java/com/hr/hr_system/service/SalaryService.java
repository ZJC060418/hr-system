package com.hr.hr_system.service;

import com.hr.hr_system.entity.Attendance;
import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.entity.EmployeeLevel;
import com.hr.hr_system.entity.Salary;
import com.hr.hr_system.mapper.AttendanceMapper;
import com.hr.hr_system.mapper.EmployeeLevelMapper;
import com.hr.hr_system.mapper.EmployeeMapper;
import com.hr.hr_system.mapper.SalaryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SalaryService {
    
    @Autowired
    private SalaryMapper salaryMapper;
    
    @Autowired
    private EmployeeMapper employeeMapper;
    
    @Autowired
    private EmployeeLevelMapper employeeLevelMapper;
    
    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private EmployeeService employeeService;

    /**
     * 薪资可见性过滤：
     * - 总经理：看全部
     * - 部门经理/组长：看下级全部 + 自己已发布
     * - 普通员工/试用：只看自己已发布
     */
    private List<Salary> filterByPermission(List<Salary> salaries) {
        if (currentUserService.isAdmin()) return salaries;
        Employee current = currentUserService.getCurrentEmployee();
        if (current == null) return Collections.emptyList();
        
        List<Employee> accessible = employeeService.findAll();
        Set<Long> accessibleIds = accessible.stream().map(Employee::getId).collect(Collectors.toSet());
        
        return salaries.stream().filter(s -> {
            if (!accessibleIds.contains(s.getEmployeeId())) return false;
            if (s.getEmployeeId().equals(current.getId())) {
                return "PUBLISHED".equals(s.getStatus()) || "PAID".equals(s.getStatus()) || "APPROVED".equals(s.getStatus());
            }
            return true;
        }).collect(Collectors.toList());
    }

    /** 检查当前用户是否可以修改某条工资的奖金 */
    public boolean canModifyBonus(Salary salary) {
        if ("PUBLISHED".equals(salary.getStatus()) || "PAID".equals(salary.getStatus())) return false;
        if (currentUserService.isAdmin()) return true;
        Employee current = currentUserService.getCurrentEmployee();
        if (current == null) return false;
        if (salary.getEmployeeId().equals(current.getId())) return false;
        
        Employee target = employeeMapper.findById(salary.getEmployeeId());
        if (target == null) return false;
        
        if (currentUserService.isManager()) {
            return current.getDepartmentId().equals(target.getDepartmentId());
        }
        if (current.getLevelId() != null && current.getLevelId() == 3) {
            return current.getGroupId() != null && current.getGroupId().equals(target.getGroupId());
        }
        return false;
    }
    
    public List<Salary> findAll() {
        return filterByPermission(salaryMapper.findAll());
    }
    
    public List<Salary> findByEmployeeId(Long employeeId) {
        List<Salary> records = salaryMapper.findByEmployeeId(employeeId);
        return filterByPermission(records);
    }
    
    public List<Salary> findByMonth(LocalDate salaryMonth) {
        return filterByPermission(salaryMapper.findByMonth(salaryMonth));
    }
    
    public List<Salary> findByStatus(String status) {
        return filterByPermission(salaryMapper.findByStatus(status));
    }
    
    public Salary findById(Long id) {
        return salaryMapper.findById(id);
    }
    
    public Salary findByEmployeeIdAndMonth(Long employeeId, LocalDate salaryMonth) {
        return salaryMapper.findByEmployeeIdAndMonth(employeeId, salaryMonth);
    }
    
    public void calculateSalary(Long employeeId, int year, int month) {
        Employee employee = employeeMapper.findById(employeeId);
        if (employee == null) return;
        
        EmployeeLevel level = employeeLevelMapper.findById(employee.getLevelId());
        if (level == null) return;
        
        LocalDate salaryMonth = LocalDate.of(year, month, 1);
        Salary existingSalary = salaryMapper.findByEmployeeIdAndMonth(employeeId, salaryMonth);
        
        Salary salary = existingSalary != null ? existingSalary : new Salary();
        salary.setEmployeeId(employeeId);
        salary.setSalaryMonth(salaryMonth);
        salary.setBaseSalary(level.getBaseSalary());
        
        BigDecimal totalFine = calculateTotalFine(employeeId, year, month);
        salary.setFine(totalFine);
        salary.setBonus(existingSalary != null && existingSalary.getBonus() != null ? existingSalary.getBonus() : BigDecimal.ZERO);
        salary.setDeduction(BigDecimal.ZERO);
        
        BigDecimal netSalary = level.getBaseSalary().add(salary.getBonus()).subtract(totalFine);
        salary.setNetSalary(netSalary);
        salary.setStatus("CALCULATED");
        
        if (existingSalary == null) {
            salaryMapper.insert(salary);
        } else {
            salaryMapper.update(salary);
        }
    }
    
    public void calculateAllSalaries(int year, int month) {
        List<Employee> employees = employeeMapper.findByStatus("ACTIVE");
        for (Employee employee : employees) {
            calculateSalary(employee.getId(), year, month);
        }
    }
    
    /** 总经理发布工资 */
    public void publishAllSalaries(int year, int month) {
        LocalDate salaryMonth = LocalDate.of(year, month, 1);
        List<Salary> salaries = salaryMapper.findByMonth(salaryMonth);
        for (Salary s : salaries) {
            if ("CALCULATED".equals(s.getStatus())) {
                s.setStatus("PUBLISHED");
                s.setApproverId(currentUserService.getCurrentEmployee().getId());
                s.setApproveTime(LocalDateTime.now());
                salaryMapper.update(s);
            }
        }
    }
    
    public void setBonus(Long salaryId, BigDecimal bonus) {
        Salary salary = salaryMapper.findById(salaryId);
        if (salary != null && canModifyBonus(salary)) {
            salary.setBonus(bonus);
            salary.setNetSalary(salary.getBaseSalary().add(bonus).subtract(salary.getFine()).subtract(salary.getDeduction()));
            salaryMapper.update(salary);
        }
    }
    
    public void paySalary(Long salaryId) {
        Salary salary = salaryMapper.findById(salaryId);
        if (salary != null && "PUBLISHED".equals(salary.getStatus())) {
            salary.setStatus("PAID");
            salary.setPaidTime(LocalDateTime.now());
            salaryMapper.update(salary);
        }
    }
    
    private BigDecimal calculateTotalFine(Long employeeId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        
        List<Attendance> attendances = attendanceMapper.findByDateRange(startDate, endDate);
        BigDecimal totalFine = BigDecimal.ZERO;
        
        for (Attendance attendance : attendances) {
            if (attendance.getEmployeeId().equals(employeeId) && attendance.getFineAmount() != null) {
                totalFine = totalFine.add(attendance.getFineAmount());
            }
        }
        return totalFine;
    }
    
    /** 数据总览：不过滤权限，全公司视角 */
    public Map<String, Object> getStatistics(LocalDate startMonth, LocalDate endMonth) {
        Map<String, Object> stats = new HashMap<>();
        List<Salary> salaries;
        
        if (startMonth != null) {
            salaries = salaryMapper.findByMonth(startMonth);
        } else {
            salaries = salaryMapper.findAll();
        }
        
        BigDecimal totalNetSalary = BigDecimal.ZERO;
        int paidCount = 0;
        
        for (Salary s : salaries) {
            totalNetSalary = totalNetSalary.add(s.getNetSalary());
            if ("PAID".equals(s.getStatus())) paidCount++;
        }
        
        stats.put("totalSalaries", salaries.size());
        stats.put("totalNetSalary", totalNetSalary);
        stats.put("paidCount", paidCount);
        if (!salaries.isEmpty()) {
            stats.put("avgSalary", totalNetSalary.divide(new BigDecimal(salaries.size()), 2, RoundingMode.HALF_UP));
        } else {
            stats.put("avgSalary", BigDecimal.ZERO);
        }
        return stats;
    }
}
