package com.hr.hr_system.service;

import com.hr.hr_system.entity.Employee;
import com.hr.hr_system.entity.Role;
import com.hr.hr_system.entity.User;
import com.hr.hr_system.mapper.EmployeeMapper;
import com.hr.hr_system.mapper.UserMapper;
import com.hr.hr_system.mapper.UserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService implements UserDetailsService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private EmployeeMapper employeeMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public List<User> findAll() {
        return userMapper.findAll();
    }
    
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    public User findByUsername(String username) {
        User user = userMapper.findByUsername(username);
        if (user != null) {
            List<Role> roles = userRoleMapper.findRolesByUserId(user.getId());
            List<String> roleNames = new ArrayList<>();
            for (Role role : roles) {
                roleNames.add(role.getName());
            }
            user.setRoles(roleNames);
        }
        return user;
    }
    
    public User findByEmployeeId(Long employeeId) {
        return userMapper.findByEmployeeId(employeeId);
    }
    
    public void insert(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        userMapper.insert(user);
    }
    
    public void update(User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userMapper.update(user);
    }
    
    public void delete(Long id) {
        userRoleMapper.deleteByUserId(id);
        userMapper.delete(id);
    }
    
    public void assignRole(Long userId, Long roleId) {
        userRoleMapper.insert(userId, roleId);
    }
    
    public void removeRoles(Long userId) {
        userRoleMapper.deleteByUserId(userId);
    }
    
    /** 注册：验证员工姓名和编号匹配后创建用户 */
    public void register(String username, String employeeNo, String employeeName, String password) {
        Employee emp = employeeMapper.findByEmployeeNo(employeeNo);
        if (emp == null) {
            throw new RuntimeException("员工编号不存在");
        }
        if (!emp.getName().equals(employeeName)) {
            throw new RuntimeException("员工姓名与编号不匹配");
        }
        User existing = userMapper.findByEmployeeId(emp.getId());
        if (existing != null) {
            throw new RuntimeException("该员工已有用户账号");
        }
        User existingName = userMapper.findByUsername(username);
        if (existingName != null) {
            throw new RuntimeException("用户名已被占用");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmployeeId(emp.getId());
        user.setEnabled(true);
        userMapper.insert(user);
        
        // 默认分配 ROLE_EMPLOYEE
        userRoleMapper.insert(user.getId(), 3L);
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        
        List<Role> roles = userRoleMapper.findRolesByUserId(user.getId());
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        for (Role role : roles) {
            authorities.add(new SimpleGrantedAuthority(role.getName()));
        }
        
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            user.getEnabled(),
            true,
            true,
            true,
            authorities
        );
    }
}
