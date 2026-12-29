package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.EmployeeSkill;
import com.hr.hr_system.entity.EmployeeTraining;
import com.hr.hr_system.entity.Skill;
import com.hr.hr_system.entity.Training;
import com.hr.hr_system.mapper.SkillMapper;
import com.hr.hr_system.mapper.TrainingMapper;
import com.hr.hr_system.service.EmployeeProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employee-profile")
public class EmployeeProfileController {

    @Autowired
    private EmployeeProfileService employeeProfileService;

    @Autowired
    private SkillMapper skillMapper;

    @Autowired
    private TrainingMapper trainingMapper;

    @GetMapping("/skill-options")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Skill>> getSkillOptions() {
        return ApiResponse.success(skillMapper.findAll());
    }

    @GetMapping("/training-options")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<Training>> getTrainingOptions() {
        return ApiResponse.success(trainingMapper.findAll());
    }

    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<Map<String, Object>> getProfile(@PathVariable Long employeeId) {
        return ApiResponse.success(employeeProfileService.getEmployeeProfile(employeeId));
    }

    @GetMapping("/{employeeId}/skills")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<EmployeeSkill>> getSkills(@PathVariable Long employeeId) {
        return ApiResponse.success(employeeProfileService.findSkillsByEmployeeId(employeeId));
    }

    @PostMapping("/skills")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> addSkill(@RequestBody EmployeeSkill employeeSkill) {
        employeeProfileService.addSkill(employeeSkill);
        return ApiResponse.success("技能添加成功", null);
    }

    @PutMapping("/skills/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> updateSkill(@PathVariable Long id, @RequestBody EmployeeSkill employeeSkill) {
        employeeSkill.setId(id);
        employeeProfileService.updateSkill(employeeSkill);
        return ApiResponse.success("技能更新成功", null);
    }

    @DeleteMapping("/skills/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> deleteSkill(@PathVariable Long id) {
        employeeProfileService.deleteSkill(id);
        return ApiResponse.success("技能删除成功", null);
    }

    @GetMapping("/{employeeId}/trainings")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ApiResponse<List<EmployeeTraining>> getTrainings(@PathVariable Long employeeId) {
        return ApiResponse.success(employeeProfileService.findTrainingsByEmployeeId(employeeId));
    }

    @PostMapping("/trainings")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> addTraining(@RequestBody EmployeeTraining employeeTraining) {
        employeeProfileService.addTraining(employeeTraining);
        return ApiResponse.success("培训记录添加成功", null);
    }

    @PutMapping("/trainings/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> updateTraining(@PathVariable Long id, @RequestBody EmployeeTraining employeeTraining) {
        employeeTraining.setId(id);
        employeeProfileService.updateTraining(employeeTraining);
        return ApiResponse.success("培训记录更新成功", null);
    }

    @DeleteMapping("/trainings/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<Void> deleteTraining(@PathVariable Long id) {
        employeeProfileService.deleteTraining(id);
        return ApiResponse.success("培训记录删除成功", null);
    }
}
