package com.hr.hr_system.service;

import com.hr.hr_system.entity.Attendance;
import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.mapper.AttendanceMapper;
import com.hr.hr_system.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttendanceService {
    
    private static final LocalTime CHECK_IN_TIME = LocalTime.of(9, 0);
    private static final int LATE_THRESHOLD_MINUTES = 120;
    private static final BigDecimal ABSENT_FINE = new BigDecimal("100");
    private static final int CHUNK_LATE_FINE = 10;
    private static final int CHUNK_MINUTES = 30;
    private static final int FINE_PER_MINUTE = 1;

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private EmployeeService employeeService;

    private List<Attendance> filterByPermission(List<Attendance> attendances) {
        if (currentUserService.isAdmin()) return attendances;
        List<Long> accessibleIds = employeeService.findAll().stream().map(Employee::getId).collect(Collectors.toList());
        return attendances.stream().filter(a -> accessibleIds.contains(a.getEmployeeId())).collect(Collectors.toList());
    }

    public List<Attendance> findAll() {
        return filterByPermission(attendanceMapper.findAll());
    }
    
    public List<Attendance> findByEmployeeId(Long employeeId) {
        List<Attendance> records = attendanceMapper.findByEmployeeId(employeeId);
        return filterByPermission(records);
    }
    
    public List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return filterByPermission(attendanceMapper.findByDateRange(startDate, endDate));
    }
    
    public List<Attendance> findByStatus(String status) {
        return filterByPermission(attendanceMapper.findByStatus(status));
    }
    
    public Attendance findById(Long id) {
        return attendanceMapper.findById(id);
    }

    /** 签到——自动获取当前用户 */
    public void checkIn() {
        Employee emp = currentUserService.getCurrentEmployee();
        if (emp == null) throw new RuntimeException("无法获取当前用户员工信息");
        
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceMapper.findByEmployeeIdAndDate(emp.getId(), today);
        
        if (attendance == null) {
            attendance = new Attendance();
            attendance.setEmployeeId(emp.getId());
            attendance.setAttendanceDate(today);
            attendance.setTypeId(1L);
            attendance.setStatus("APPROVED");
        }
        
        LocalTime now = LocalTime.now();
        attendance.setCheckInTime(now);
        
        int lateMinutes = calculateLateMinutes(now);
        attendance.setLateMinutes(lateMinutes);
        
        boolean isAbsent = lateMinutes >= LATE_THRESHOLD_MINUTES;
        attendance.setIsAbsent(isAbsent);
        
        if (attendance.getCheckOutTime() != null) {
            attendance.setIsAbsent(false);
        }
        
        attendance.setFineAmount(calculateFine(lateMinutes, isAbsent));
        
        if (attendance.getId() == null) {
            attendanceMapper.insert(attendance);
        } else {
            attendanceMapper.update(attendance);
        }
    }

    /** 签离——自动获取当前用户 */
    public void checkOut() {
        Employee emp = currentUserService.getCurrentEmployee();
        if (emp == null) throw new RuntimeException("无法获取当前用户员工信息");
        
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceMapper.findByEmployeeIdAndDate(emp.getId(), today);
        
        if (attendance == null) {
            attendance = new Attendance();
            attendance.setEmployeeId(emp.getId());
            attendance.setAttendanceDate(today);
            attendance.setTypeId(1L);
            attendance.setStatus("APPROVED");
        }
        
        attendance.setCheckOutTime(LocalTime.now());
        
        if (attendance.getCheckInTime() != null) {
            attendance.setIsAbsent(false);
            int lateMinutes = calculateLateMinutes(attendance.getCheckInTime());
            attendance.setLateMinutes(lateMinutes);
            attendance.setFineAmount(calculateFine(lateMinutes, false));
        }
        
        if (attendance.getId() == null) {
            attendanceMapper.insert(attendance);
        } else {
            attendanceMapper.update(attendance);
        }
    }

    /** 上级将缺勤记录改为外出/出差，需输入理由 */
    public void reassignAbsence(Long attendanceId, Long typeId, String reason) {
        Attendance attendance = attendanceMapper.findById(attendanceId);
        if (attendance == null) return;
        
        Employee current = currentUserService.getCurrentEmployee();
        if (current == null) return;
        
        Employee target = employeeMapper.findById(attendance.getEmployeeId());
        if (target == null) return;
        
        // 权限检查：上级才能改
        boolean canReassign = currentUserService.isAdmin();
        if (!canReassign && currentUserService.isManager()) {
            canReassign = current.getDepartmentId() != null && current.getDepartmentId().equals(target.getDepartmentId());
        }
        if (!canReassign && current.getLevelId() != null && current.getLevelId() == 3) {
            canReassign = current.getGroupId() != null && current.getGroupId().equals(target.getGroupId());
        }
        if (!canReassign) throw new RuntimeException("无权限修改此考勤记录");
        
        attendance.setTypeId(typeId);
        attendance.setLeaveReason(reason);
        attendance.setIsAbsent(false);
        attendance.setFineAmount(BigDecimal.ZERO);
        attendance.setStatus("APPROVED");
        attendance.setApproverId(current.getId());
        attendance.setApproveTime(LocalDateTime.now());
        attendanceMapper.update(attendance);
    }

    /** 每日缺勤检测：检查所有在职员工当天是否考勤 */
    public void detectDailyAbsence() {
        LocalDate today = LocalDate.now();
        List<Employee> activeEmployees = employeeMapper.findByStatus("ACTIVE");
        
        for (Employee emp : activeEmployees) {
            Attendance existing = attendanceMapper.findByEmployeeIdAndDate(emp.getId(), today);
            if (existing == null) {
                Attendance absent = new Attendance();
                absent.setEmployeeId(emp.getId());
                absent.setAttendanceDate(today);
                absent.setTypeId(1L);
                absent.setStatus("APPROVED");
                absent.setLateMinutes(0);
                absent.setIsAbsent(true);
                absent.setFineAmount(ABSENT_FINE);
                attendanceMapper.insert(absent);
            }
        }
    }

    private int calculateLateMinutes(LocalTime checkInTime) {
        if (checkInTime.isBefore(CHECK_IN_TIME) || checkInTime.equals(CHECK_IN_TIME)) return 0;
        return (int) java.time.Duration.between(CHECK_IN_TIME, checkInTime).toMinutes();
    }

    private BigDecimal calculateFine(int lateMinutes, boolean isAbsent) {
        if (isAbsent) return ABSENT_FINE;
        if (lateMinutes <= 0) return BigDecimal.ZERO;
        if (lateMinutes < 30) return new BigDecimal(FINE_PER_MINUTE * lateMinutes);
        int chunks = lateMinutes / CHUNK_MINUTES;
        return new BigDecimal(chunks * CHUNK_LATE_FINE);
    }

    public Map<String, Object> getStatistics(Long employeeId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();
        List<Attendance> attendances;
        
        if (startDate != null && endDate != null) {
            attendances = attendanceMapper.findByDateRange(startDate, endDate);
        } else if (employeeId != null) {
            attendances = attendanceMapper.findByEmployeeId(employeeId);
        } else {
            attendances = attendanceMapper.findAll();
        }
        attendances = filterByPermission(attendances);
        
        stats.put("totalCount", attendances.size());
        stats.put("absentCount", attendances.stream().filter(Attendance::getIsAbsent).count());
        stats.put("lateCount", attendances.stream().filter(a -> a.getLateMinutes() != null && a.getLateMinutes() > 0).count());
        BigDecimal totalFine = attendances.stream().map(a -> a.getFineAmount() != null ? a.getFineAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalFine", totalFine);
        return stats;
    }
}
