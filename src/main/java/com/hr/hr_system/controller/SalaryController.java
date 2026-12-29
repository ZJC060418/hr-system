package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.Salary;
import com.hr.hr_system.service.CurrentUserService;
import com.hr.hr_system.service.PdfService;
import com.hr.hr_system.service.SalaryService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {
    
    @Autowired
    private SalaryService salaryService;
    
    @Autowired
    private PdfService pdfService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Salary>> getAll() {
        return ApiResponse.success(salaryService.findAll());
    }
    
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Salary>> getByEmployeeId(@PathVariable Long employeeId) {
        return ApiResponse.success(salaryService.findByEmployeeId(employeeId));
    }
    
    @GetMapping("/month")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Salary>> getByMonth(@RequestParam String salaryMonth) {
        return ApiResponse.success(salaryService.findByMonth(LocalDate.parse(salaryMonth)));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Salary>> getByStatus(@PathVariable String status) {
        return ApiResponse.success(salaryService.findByStatus(status));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Salary> getById(@PathVariable Long id) {
        return ApiResponse.success(salaryService.findById(id));
    }
    
    @PostMapping("/calculate/{employeeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> calculateSalary(@PathVariable Long employeeId, @RequestParam int year, @RequestParam int month) {
        salaryService.calculateSalary(employeeId, year, month);
        return ApiResponse.success("工资计算完成", null);
    }
    
    @PostMapping("/calculate-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> calculateAllSalaries(@RequestParam int year, @RequestParam int month) {
        salaryService.calculateAllSalaries(year, month);
        return ApiResponse.success("所有员工工资计算完成", null);
    }
    
    @PutMapping("/{id}/bonus")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Void> setBonus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BigDecimal bonus = new BigDecimal(body.get("bonus").toString());
        salaryService.setBonus(id, bonus);
        return ApiResponse.success("奖金设置成功", null);
    }
    
    @GetMapping("/{id}/can-modify")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Boolean> canModify(@PathVariable Long id) {
        Salary salary = salaryService.findById(id);
        return ApiResponse.success(salary != null && salaryService.canModifyBonus(salary));
    }
    
    @PostMapping("/publish-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> publishAllSalaries(@RequestParam int year, @RequestParam int month) {
        salaryService.publishAllSalaries(year, month);
        return ApiResponse.success("工资已发布", null);
    }
    
    @PutMapping("/{id}/pay")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> paySalary(@PathVariable Long id) {
        salaryService.paySalary(id);
        return ApiResponse.success("工资已发放", null);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) String startMonth,
            @RequestParam(required = false) String endMonth) {
        LocalDate start = startMonth != null ? LocalDate.parse(startMonth) : 
                          (year != null && month != null ? LocalDate.of(year, month, 1) : null);
        return ApiResponse.success(salaryService.getStatistics(start, endMonth != null ? LocalDate.parse(endMonth) : null));
    }
    
    /** 工资PDF下载 */
    @GetMapping("/download-pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public void downloadPdf(@RequestParam int year, @RequestParam int month, HttpServletResponse response) throws IOException {
        List<Salary> salaries = salaryService.findByMonth(LocalDate.of(year, month, 1));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Salary s : salaries) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("姓名", s.getEmployeeName() != null ? s.getEmployeeName() : "");
            row.put("基本工资", s.getBaseSalary() != null ? s.getBaseSalary().toString() : "");
            row.put("奖金", s.getBonus() != null ? s.getBonus().toString() : "");
            row.put("扣款", s.getDeduction() != null ? s.getDeduction().toString() : "");
            row.put("罚款", s.getFine() != null ? s.getFine().toString() : "");
            row.put("实发", s.getNetSalary() != null ? s.getNetSalary().toString() : "");
            row.put("状态", "PUBLISHED".equals(s.getStatus()) ? "已发布" : "CALCULATED".equals(s.getStatus()) ? "已计算" : "已发放");
            rows.add(row);
        }
        byte[] pdfBytes = pdfService.generateSalaryPdf(year + "年" + month + "月 工资表",
                new String[]{"姓名", "基本工资", "奖金", "扣款", "罚款", "实发", "状态"}, rows);
        
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + 
                URLEncoder.encode(year + "_" + month + "_工资表.pdf", StandardCharsets.UTF_8));
        response.getOutputStream().write(pdfBytes);
    }
}
