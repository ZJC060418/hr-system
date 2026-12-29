package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.Role;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserRoleMapper {
    List<Role> findRolesByUserId(Long userId);
    void insert(Long userId, Long roleId);
    void deleteByUserId(Long userId);
    void deleteByRoleId(Long roleId);
}
