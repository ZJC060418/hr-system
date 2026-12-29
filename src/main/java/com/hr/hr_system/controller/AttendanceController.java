package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.Attendance;
import com.hr.hr_system.service.AttendanceService;
import com.hr.hr_system.service.PdfService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    
    @Autowired
    private AttendanceService attendanceService;
    
    @Autowired
    private PdfService pdfService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Attendance>> getAll() {
        return ApiResponse.success(attendanceService.findAll());
    }
    
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Attendance>> getByEmployeeId(@PathVariable Long employeeId) {
        return ApiResponse.success(attendanceService.findByEmployeeId(employeeId));
    }
    
    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Attendance>> getByDateRange(@RequestParam String startDate, @RequestParam String endDate) {
        return ApiResponse.success(attendanceService.findByDateRange(
                LocalDate.parse(startDate), LocalDate.parse(endDate)));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Attendance>> getByStatus(@PathVariable String status) {
        return ApiResponse.success(attendanceService.findByStatus(status));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Attendance> getById(@PathVariable Long id) {
        return ApiResponse.success(attendanceService.findById(id));
    }
    
    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Void> checkIn() {
        attendanceService.checkIn();
        return ApiResponse.success("签到成功", null);
    }
    
    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Void> checkOut() {
        attendanceService.checkOut();
        return ApiResponse.success("签离成功", null);
    }
    
    /** 上级将缺勤记录改为外出/出差 */
    @PutMapping("/{id}/reassign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Void> reassign(@PathVariable Long id, @RequestParam Long typeId, @RequestParam String reason) {
        attendanceService.reassignAbsence(id, typeId, reason);
        return ApiResponse.success("考勤类型已更改", null);
    }
    
    /** 每日缺勤检测 */
    @PostMapping("/detect-absence")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> detectAbsence() {
        attendanceService.detectDailyAbsence();
        return ApiResponse.success("缺勤检测完成", null);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(attendanceService.getStatistics(
                employeeId,
                startDate != null ? LocalDate.parse(startDate) : null,
                endDate != null ? LocalDate.parse(endDate) : null));
    }
    
    /** 考勤PDF下载 */
    @GetMapping("/download-pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public void downloadPdf(@RequestParam String startDate, @RequestParam String endDate, HttpServletResponse response) throws IOException {
        List<Attendance> records = attendanceService.findByDateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Attendance a : records) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("姓名", a.getEmployeeName() != null ? a.getEmployeeName() : "");
            row.put("日期", a.getAttendanceDate() != null ? a.getAttendanceDate().toString() : "");
            row.put("类型", a.getTypeName() != null ? a.getTypeName() : "正常");
            row.put("签到", a.getCheckInTime() != null ? a.getCheckInTime().toString() : "-");
            row.put("签离", a.getCheckOutTime() != null ? a.getCheckOutTime().toString() : "-");
            row.put("迟到(分)", a.getLateMinutes() != null ? a.getLateMinutes().toString() : "0");
            row.put("缺勤", a.getIsAbsent() ? "是" : "否");
            row.put("罚款", a.getFineAmount() != null ? a.getFineAmount().toString() : "0");
            row.put("原因", a.getLeaveReason() != null ? a.getLeaveReason() : "-");
            rows.add(row);
        }
        byte[] pdfBytes = pdfService.generateAttendancePdf(startDate + " 至 " + endDate + " 考勤记录",
                new String[]{"姓名", "日期", "类型", "签到", "签离", "迟到(分)", "缺勤", "罚款", "原因"}, rows);
        
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + 
                URLEncoder.encode("考勤记录_" + startDate + "_" + endDate + ".pdf", StandardCharsets.UTF_8));
        response.getOutputStream().write(pdfBytes);
    }
}
