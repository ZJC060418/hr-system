package com.hr.hr_system.service;

import com.hr.hr_system.entity.Role;
import com.hr.hr_system.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {
    
    @Autowired
    private RoleMapper roleMapper;
    
    public List<Role> findAll() {
        return roleMapper.findAll();
    }
    
    public Role findById(Long id) {
        return roleMapper.findById(id);
    }
    
    public Role findByName(String name) {
        return roleMapper.findByName(name);
    }
    
    public void insert(Role role) {
        roleMapper.insert(role);
    }
    
    public void update(Role role) {
        roleMapper.update(role);
    }
    
    public void delete(Long id) {
        roleMapper.delete(id);
    }
}
