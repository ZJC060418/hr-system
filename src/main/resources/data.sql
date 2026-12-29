INSERT IGNORE INTO employee (employee_no, name, gender, email, phone, hire_date, level_id, department_id, group_id, status, address) VALUES
('EMP001', '张三', '男', 'zhangsan@hr.com', '13800138001', '2020-01-15', 5, NULL, NULL, 'ACTIVE', '北京市朝阳区'),
('EMP002', '李四', '女', 'lisi@hr.com', '13800138002', '2021-03-20', 4, 1, NULL, 'ACTIVE', '北京市海淀区'),
('EMP003', '王五', '男', 'wangwu@hr.com', '13800138003', '2022-06-10', 3, 1, 1, 'ACTIVE', '北京市西城区'),
('EMP004', '赵六', '女', 'zhaoliu@hr.com', '13800138004', '2023-01-05', 2, 1, 1, 'ACTIVE', '北京市东城区'),
('EMP005', '钱七', '男', 'qianqi@hr.com', '13800138005', '2024-05-15', 1, 1, 2, 'ACTIVE', '北京市丰台区'),
('EMP006', '孙八', '女', 'sunba@hr.com', '13800138006', '2021-08-20', 4, 2, NULL, 'ACTIVE', '上海市浦东新区'),
('EMP007', '周九', '男', 'zhoujiu@hr.com', '13800138007', '2022-11-10', 2, 2, 4, 'ACTIVE', '上海市静安区'),
('EMP008', '吴十', '女', 'wushi@hr.com', '13800138008', '2023-04-05', 4, 3, NULL, 'ACTIVE', '广州市天河区');

INSERT IGNORE INTO employee_skill (employee_id, skill_id, proficiency_level, acquired_date) VALUES
(1, 1, 'ADVANCED', '2020-01-15'),
(1, 3, 'ADVANCED', '2020-01-15'),
(1, 4, 'ADVANCED', '2021-06-01'),
(2, 1, 'ADVANCED', '2021-03-20'),
(2, 2, 'INTERMEDIATE', '2022-01-01'),
(3, 1, 'INTERMEDIATE', '2022-06-10'),
(3, 3, 'INTERMEDIATE', '2023-01-01'),
(4, 1, 'BEGINNER', '2023-01-05'),
(4, 2, 'INTERMEDIATE', '2023-06-01'),
(5, 1, 'BEGINNER', '2024-05-15'),
(6, 5, 'ADVANCED', '2021-08-20'),
(7, 5, 'INTERMEDIATE', '2022-11-10'),
(8, 5, 'ADVANCED', '2023-04-05');

INSERT IGNORE INTO training (name, description, start_date, end_date, location) VALUES
('Java高级培训', 'Java进阶技术培训', '2026-05-10', '2026-05-20', '北京总部'),
('项目管理培训', 'PMP项目管理认证培训', '2026-05-01', '2026-05-10', '上海分公司'),
('数据库优化培训', 'MySQL性能优化培训', '2026-06-15', '2026-06-25', '广州分公司');

INSERT IGNORE INTO employee_training (employee_id, training_id, result, score) VALUES
(1, 1, 'PASS', 95),
(2, 1, 'PASS', 92),
(3, 1, 'PASS', 88),
(1, 2, 'PASS', 90),
(2, 3, 'PASS', 85),
(3, 3, 'PASS', 80);

INSERT IGNORE INTO attendance (employee_id, attendance_date, check_in_time, check_out_time, type_id, status, late_minutes, is_absent, fine_amount) VALUES
(1, '2026-06-29', '08:55:00', '18:00:00', 1, 'APPROVED', 0, 0, 0),
(2, '2026-06-29', '09:05:00', '18:30:00', 1, 'APPROVED', 5, 0, 10),
(3, '2026-06-29', '10:30:00', '18:00:00', 1, 'APPROVED', 90, 0, 30),
(4, '2026-06-29', NULL, NULL, 1, 'APPROVED', 0, 1, 100),
(5, '2026-06-29', '09:15:00', '18:00:00', 1, 'APPROVED', 15, 0, 20),
(1, '2026-06-30', '08:50:00', '18:00:00', 1, 'APPROVED', 0, 0, 0),
(2, '2026-06-30', '09:00:00', '18:00:00', 1, 'APPROVED', 0, 0, 0),
(3, '2026-06-30', '08:45:00', '12:00:00', 2, 'APPROVED', 0, 0, 0),
(4, '2026-06-30', '08:55:00', '18:00:00', 1, 'APPROVED', 0, 0, 0),
(5, '2026-06-30', '08:58:00', '18:00:00', 1, 'APPROVED', 0, 0, 0);

INSERT IGNORE INTO salary (employee_id, salary_month, base_salary, bonus, deduction, fine, net_salary, status, approver_id, approve_time, paid_time) VALUES
(1, '2026-06-01', 25000.00, 10000.00, 0, 0, 35000.00, 'PUBLISHED', 1, '2026-06-30 09:00:00', '2026-06-30 10:00:00'),
(2, '2026-06-01', 12000.00, 5000.00, 0, 10, 16990.00, 'PUBLISHED', 1, '2026-06-30 09:00:00', '2026-06-30 10:00:00'),
(3, '2026-06-01', 7000.00, 2000.00, 0, 30, 8970.00, 'PUBLISHED', 2, '2026-06-30 09:00:00', '2026-06-30 10:00:00'),
(4, '2026-06-01', 5000.00, 1000.00, 0, 100, 5900.00, 'PUBLISHED', 2, '2026-06-30 09:00:00', '2026-06-30 10:00:00'),
(5, '2026-06-01', 3000.00, 500.00, 0, 20, 3480.00, 'PUBLISHED', 2, '2026-06-30 09:00:00', '2026-06-30 10:00:00');

-- 用户和角色数据由 DataInitializer.java 在应用启动时自动创建（通过BCrypt加密密码）
