package com.hr.hr_system.service;

import com.hr.hr_system.entity.Attendance;
import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.entity.EmployeeLevel;
import com.hr.hr_system.entity.Role;
import com.hr.hr_system.entity.Salary;
import com.hr.hr_system.entity.User;
import com.hr.hr_system.mapper.AttendanceMapper;
import com.hr.hr_system.mapper.EmployeeLevelMapper;
import com.hr.hr_system.mapper.EmployeeMapper;
import com.hr.hr_system.mapper.SalaryMapper;
import com.hr.hr_system.mapper.UserMapper;
import com.hr.hr_system.mapper.UserRoleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private AttendanceMapper attendanceMapper;

    @Mock
    private SalaryMapper salaryMapper;

    @Mock
    private EmployeeLevelMapper employeeLevelMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeService employeeServiceUnderTest;

    @InjectMocks
    private AttendanceService attendanceService;

    @InjectMocks
    private SalaryService salaryService;

    @InjectMocks
    private UserService userService;

    private Employee employee(long id, long levelId, long departmentId, long groupId) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setLevelId(levelId);
        employee.setDepartmentId(departmentId);
        employee.setGroupId(groupId);
        return employee;
    }

    private EmployeeLevel level(String name, String salary) {
        EmployeeLevel level = new EmployeeLevel();
        level.setName(name);
        level.setBaseSalary(new BigDecimal(salary));
        return level;
    }

    private Salary salary(long id, long employeeId, String status) {
        Salary salary = new Salary();
        salary.setId(id);
        salary.setEmployeeId(employeeId);
        salary.setBaseSalary(new BigDecimal("5000"));
        salary.setBonus(BigDecimal.ZERO);
        salary.setDeduction(new BigDecimal("50"));
        salary.setFine(new BigDecimal("100"));
        salary.setNetSalary(new BigDecimal("4850"));
        salary.setStatus(status);
        return salary;
    }

    @Test
    void basicEmployeeCannotAddEmployee() {
        when(currentUserService.getCurrentEmployee())
                .thenReturn(employee(1, 2, 1, 1));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> employeeServiceUnderTest.insert(new Employee())
        );

        assertEquals("无权限添加员工", exception.getMessage());
        verify(employeeMapper, never()).insert(any());
    }

    @Test
    void managerCanAddEmployeeInOwnDepartment() {
        when(currentUserService.getCurrentEmployee())
                .thenReturn(employee(1, 4, 1, 1));
        Employee newEmployee = employee(2, 2, 1, 2);

        employeeServiceUnderTest.insert(newEmployee);

        assertEquals("ACTIVE", newEmployee.getStatus());
        verify(employeeMapper).insert(newEmployee);
    }

    @Test
    void managerCannotAddEmployeeInAnotherDepartment() {
        when(currentUserService.getCurrentEmployee())
                .thenReturn(employee(1, 4, 1, 1));
        Employee newEmployee = employee(2, 2, 2, 2);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> employeeServiceUnderTest.insert(newEmployee)
        );

        assertEquals("部门经理只能添加本部门员工", exception.getMessage());
        verify(employeeMapper, never()).insert(any());
    }

    @Test
    void resignMarksEmployeeAsResigned() {
        Employee current = employee(8, 2, 1, 1);
        current.setStatus("ACTIVE");
        when(employeeMapper.findById(8L)).thenReturn(current);

        employeeServiceUnderTest.resign(8L);

        assertEquals("RESIGNED", current.getStatus());
        assertEquals(LocalDate.now(), current.getResignationDate());
        verify(employeeMapper).update(current);
    }

    @Test
    void checkInCreatesAttendanceForCurrentEmployee() {
        Employee current = employee(10, 2, 1, 1);
        when(currentUserService.getCurrentEmployee()).thenReturn(current);
        when(attendanceMapper.findByEmployeeIdAndDate(eq(10L), any(LocalDate.class)))
                .thenReturn(null);

        attendanceService.checkIn();

        ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
        verify(attendanceMapper).insert(captor.capture());
        Attendance inserted = captor.getValue();
        assertEquals(10L, inserted.getEmployeeId());
        assertEquals(LocalDate.now(), inserted.getAttendanceDate());
        assertEquals(1L, inserted.getTypeId());
        assertEquals("APPROVED", inserted.getStatus());
        assertNotNull(inserted.getCheckInTime());
    }

    @Test
    void checkOutCalculatesLateMinutesAndFine() {
        Employee current = employee(11, 2, 1, 1);
        Attendance attendance = new Attendance();
        attendance.setId(3L);
        attendance.setEmployeeId(11L);
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setCheckInTime(LocalTime.of(10, 0));
        attendance.setStatus("APPROVED");
        when(currentUserService.getCurrentEmployee()).thenReturn(current);
        when(attendanceMapper.findByEmployeeIdAndDate(eq(11L), any(LocalDate.class)))
                .thenReturn(attendance);

        attendanceService.checkOut();

        ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
        verify(attendanceMapper).update(captor.capture());
        Attendance updated = captor.getValue();
        assertEquals(60, updated.getLateMinutes());
        assertEquals(new BigDecimal("20"), updated.getFineAmount());
        assertFalse(updated.getIsAbsent());
    }

    @Test
    void dailyAbsenceCheckInsertsOnlyMissingEmployees() {
        Employee present = employee(11, 2, 1, 1);
        Employee missing = employee(12, 2, 1, 1);
        when(employeeMapper.findByStatus("ACTIVE")).thenReturn(List.of(present, missing));
        when(attendanceMapper.findByEmployeeIdAndDate(eq(11L), any(LocalDate.class)))
                .thenReturn(new Attendance());
        when(attendanceMapper.findByEmployeeIdAndDate(eq(12L), any(LocalDate.class)))
                .thenReturn(null);

        attendanceService.detectDailyAbsence();

        ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
        verify(attendanceMapper).insert(captor.capture());
        Attendance inserted = captor.getValue();
        assertEquals(12L, inserted.getEmployeeId());
        assertTrue(inserted.getIsAbsent());
        assertEquals(new BigDecimal("100"), inserted.getFineAmount());
    }

    @Test
    void basicEmployeeCannotReassignAttendance() {
        Attendance attendance = new Attendance();
        attendance.setId(1L);
        attendance.setEmployeeId(20L);
        Employee target = employee(20, 2, 1, 1);
        Employee current = employee(21, 2, 1, 1);
        when(attendanceMapper.findById(1L)).thenReturn(attendance);
        when(currentUserService.getCurrentEmployee()).thenReturn(current);
        when(employeeMapper.findById(20L)).thenReturn(target);
        when(currentUserService.isAdmin()).thenReturn(false);
        when(currentUserService.isManager()).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> attendanceService.reassignAbsence(1L, 2L, "外出")
        );

        assertEquals("无权限修改此考勤记录", exception.getMessage());
        verify(attendanceMapper, never()).update(any());
    }

    @Test
    void calculateSalaryCreatesNetSalaryFromAttendanceFines() {
        Employee current = employee(5, 2, 1, 1);
        when(employeeMapper.findById(5L)).thenReturn(current);
        when(employeeLevelMapper.findById(2L)).thenReturn(level("普通员工", "5000"));
        when(salaryMapper.findByEmployeeIdAndMonth(eq(5L), any(LocalDate.class)))
                .thenReturn(null);
        Attendance ownFine = new Attendance();
        ownFine.setEmployeeId(5L);
        ownFine.setFineAmount(new BigDecimal("50"));
        Attendance otherFine = new Attendance();
        otherFine.setEmployeeId(6L);
        otherFine.setFineAmount(new BigDecimal("100"));
        when(attendanceMapper.findByDateRange(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(ownFine, otherFine));

        salaryService.calculateSalary(5L, 2026, 12);

        ArgumentCaptor<Salary> captor = ArgumentCaptor.forClass(Salary.class);
        verify(salaryMapper).insert(captor.capture());
        Salary inserted = captor.getValue();
        assertEquals(new BigDecimal("5000"), inserted.getBaseSalary());
        assertEquals(new BigDecimal("50"), inserted.getFine());
        assertEquals(new BigDecimal("4950"), inserted.getNetSalary());
        assertEquals("CALCULATED", inserted.getStatus());
    }

    @Test
    void recalculatingSalaryPreservesExistingBonus() {
        Employee current = employee(5, 2, 1, 1);
        Salary existing = salary(7, 5, "PUBLISHED");
        existing.setBonus(new BigDecimal("500"));
        when(employeeMapper.findById(5L)).thenReturn(current);
        when(employeeLevelMapper.findById(2L)).thenReturn(level("普通员工", "5000"));
        when(salaryMapper.findByEmployeeIdAndMonth(eq(5L), any(LocalDate.class)))
                .thenReturn(existing);
        when(attendanceMapper.findByDateRange(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());

        salaryService.calculateSalary(5L, 2026, 12);

        assertEquals(new BigDecimal("500"), existing.getBonus());
        assertEquals(new BigDecimal("5500"), existing.getNetSalary());
        verify(salaryMapper).update(existing);
        verify(salaryMapper, never()).insert(any());
    }

    @Test
    void adminCanModifyBonusAndNetSalaryIsRecomputed() {
        Salary salary = salary(3, 30, "CALCULATED");
        when(salaryMapper.findById(3L)).thenReturn(salary);
        when(currentUserService.isAdmin()).thenReturn(true);

        salaryService.setBonus(3L, new BigDecimal("800"));

        assertEquals(new BigDecimal("800"), salary.getBonus());
        assertEquals(new BigDecimal("5650"), salary.getNetSalary());
        verify(salaryMapper).update(salary);
    }

    @Test
    void publishedSalaryCanBeMarkedPaid() {
        Salary salary = salary(9, 30, "PUBLISHED");
        when(salaryMapper.findById(9L)).thenReturn(salary);

        salaryService.paySalary(9L);

        assertEquals("PAID", salary.getStatus());
        assertNotNull(salary.getPaidTime());
        verify(salaryMapper).update(salary);
    }

    @Test
    void calculatedSalaryCannotBeMarkedPaidDirectly() {
        Salary salary = salary(10, 30, "CALCULATED");
        when(salaryMapper.findById(10L)).thenReturn(salary);

        salaryService.paySalary(10L);

        assertEquals("CALCULATED", salary.getStatus());
        verify(salaryMapper, never()).update(any());
    }

    @Test
    void registerCreatesUserWithEmployeeRole() {
        Employee employee = employee(25, 2, 1, 1);
        employee.setEmployeeNo("E025");
        employee.setName("测试员工");
        when(employeeMapper.findByEmployeeNo("E025")).thenReturn(employee);
        when(userMapper.findByEmployeeId(25L)).thenReturn(null);
        when(userMapper.findByUsername("new-user")).thenReturn(null);
        when(passwordEncoder.encode("pass123")).thenReturn("encoded-password");
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(99L);
            return null;
        }).when(userMapper).insert(any(User.class));

        userService.register("new-user", "E025", "测试员工", "pass123");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertEquals("encoded-password", captor.getValue().getPassword());
        assertEquals(25L, captor.getValue().getEmployeeId());
        verify(userRoleMapper).insert(99L, 3L);
    }

    @Test
    void loadUserMapsDatabaseRolesToSpringAuthorities() {
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("encoded");
        user.setEnabled(true);
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        Role managerRole = new Role();
        managerRole.setName("ROLE_MANAGER");
        when(userMapper.findByUsername("admin")).thenReturn(user);
        when(userRoleMapper.findRolesByUserId(1L))
                .thenReturn(List.of(adminRole, managerRole));

        UserDetails details = userService.loadUserByUsername("admin");

        assertEquals("admin", details.getUsername());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER")));
    }
}
