package com.hr.hr_system.config;

import com.hr.hr_system.entity.User;
import com.hr.hr_system.mapper.UserMapper;
import com.hr.hr_system.mapper.UserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.demo-users-enabled:false}")
    private boolean demoUsersEnabled;

    @Value("${app.demo-user-password:}")
    private String demoUserPassword;

    @Override
    public void run(String... args) {
        if (!demoUsersEnabled) {
            return;
        }
        if (demoUserPassword == null || demoUserPassword.length() < 8) {
            throw new IllegalStateException(
                "DEMO_USER_PASSWORD 至少需要 8 位字符，或者将 DEMO_USER_ENABLED 设为 false"
            );
        }

        if (userMapper.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode(demoUserPassword));
            admin.setEmployeeId(1L);
            admin.setEnabled(true);
            userMapper.insert(admin);
            userRoleMapper.insert(1L, 1L); // ROLE_ADMIN
        }

        if (userMapper.findByUsername("manager") == null) {
            User manager = new User();
            manager.setUsername("manager");
            manager.setPassword(passwordEncoder.encode(demoUserPassword));
            manager.setEmployeeId(2L);
            manager.setEnabled(true);
            userMapper.insert(manager);
            userRoleMapper.insert(2L, 2L); // ROLE_MANAGER
        }

        if (userMapper.findByUsername("employee") == null) {
            User employee = new User();
            employee.setUsername("employee");
            employee.setPassword(passwordEncoder.encode(demoUserPassword));
            employee.setEmployeeId(4L);
            employee.setEnabled(true);
            userMapper.insert(employee);
            userRoleMapper.insert(3L, 3L); // ROLE_EMPLOYEE
        }
    }
}
