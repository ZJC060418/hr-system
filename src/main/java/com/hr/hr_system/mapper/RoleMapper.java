package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Role;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RoleMapper {
    List<Role> findAll();
    Role findById(Long id);
    Role findByName(String name);
    void insert(Role role);
    void update(Role role);
    void delete(Long id);
}
