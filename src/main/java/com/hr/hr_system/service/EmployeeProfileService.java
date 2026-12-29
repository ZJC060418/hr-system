package com.hr.hr_system.service;

import com.hr.hr_system.entity.EmployeeSkill;
import com.hr.hr_system.entity.EmployeeTraining;
import com.hr.hr_system.mapper.EmployeeSkillMapper;
import com.hr.hr_system.mapper.EmployeeTrainingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeProfileService {

    @Autowired
    private EmployeeSkillMapper employeeSkillMapper;

    @Autowired
    private EmployeeTrainingMapper employeeTrainingMapper;

    public Map<String, Object> getEmployeeProfile(Long employeeId) {
        Map<String, Object> profile = new HashMap<>();
        List<EmployeeSkill> skills = employeeSkillMapper.findByEmployeeId(employeeId);
        List<EmployeeTraining> trainings = employeeTrainingMapper.findByEmployeeId(employeeId);
        profile.put("skills", skills);
        profile.put("trainings", trainings);
        return profile;
    }

    public List<EmployeeSkill> findSkillsByEmployeeId(Long employeeId) {
        return employeeSkillMapper.findByEmployeeId(employeeId);
    }

    public List<EmployeeTraining> findTrainingsByEmployeeId(Long employeeId) {
        return employeeTrainingMapper.findByEmployeeId(employeeId);
    }

    public void addSkill(EmployeeSkill employeeSkill) {
        employeeSkillMapper.insert(employeeSkill);
    }

    public void updateSkill(EmployeeSkill employeeSkill) {
        employeeSkillMapper.update(employeeSkill);
    }

    public void deleteSkill(Long id) {
        employeeSkillMapper.delete(id);
    }

    public void addTraining(EmployeeTraining employeeTraining) {
        employeeTrainingMapper.insert(employeeTraining);
    }

    public void updateTraining(EmployeeTraining employeeTraining) {
        employeeTrainingMapper.update(employeeTraining);
    }

    public void deleteTraining(Long id) {
        employeeTrainingMapper.delete(id);
    }
}
