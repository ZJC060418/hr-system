package com.hr.hr_system.controller;

import com.hr.hr_system.common.ApiResponse;
import com.hr.hr_system.entity.User;
import com.hr.hr_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<User>> getAll() {
        return ApiResponse.success(userService.findAll());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<User> getById(@PathVariable Long id) {
        return ApiResponse.success(userService.findById(id));
    }
    
    @GetMapping("/current")
    public ApiResponse<User> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return ApiResponse.success(userService.findByUsername(username));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> create(@RequestBody User user) {
        userService.insert(user);
        return ApiResponse.success("创建成功", null);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.update(user);
        return ApiResponse.success("更新成功", null);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
    
    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestParam String username, @RequestParam String employeeNo, @RequestParam String employeeName, @RequestParam String password) {
        userService.register(username, employeeNo, employeeName, password);
        return ApiResponse.success("注册成功，请登录", null);
    }
    
    @PostMapping("/{userId}/role/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> assignRole(@PathVariable Long userId, @PathVariable Long roleId) {
        userService.assignRole(userId, roleId);
        return ApiResponse.success("角色分配成功", null);
    }
}
