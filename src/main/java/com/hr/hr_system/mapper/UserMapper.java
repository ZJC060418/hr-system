package com.hr.hr_system.mapper;

import com.hr.hr_system.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    List<User> findAll();
    User findById(Long id);
    User findByUsername(String username);
    User findByEmployeeId(Long employeeId);
    void insert(User user);
    void update(User user);
    void delete(Long id);
}
