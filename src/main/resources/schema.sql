CREATE TABLE IF NOT EXISTS department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '部门ID',
    name VARCHAR(100) NOT NULL UNIQUE COMMENT '部门名称',
    description TEXT COMMENT '部门描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

CREATE TABLE IF NOT EXISTS employee_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '组别ID',
    name VARCHAR(100) NOT NULL COMMENT '组别名称',
    department_id BIGINT NOT NULL COMMENT '所属部门ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_group_department_name (name, department_id),
    FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组别表';

CREATE TABLE IF NOT EXISTS employee_level (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '级别ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '级别名称',
    base_salary DECIMAL(10,2) NOT NULL COMMENT '基本工资',
    description TEXT COMMENT '级别描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工级别表';

CREATE TABLE IF NOT EXISTS employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '员工ID',
    employee_no VARCHAR(50) NOT NULL UNIQUE COMMENT '员工编号',
    name VARCHAR(100) NOT NULL COMMENT '员工姓名',
    gender VARCHAR(10) NOT NULL COMMENT '性别',
    email VARCHAR(200) UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) UNIQUE COMMENT '电话',
    hire_date DATE NOT NULL COMMENT '入职日期',
    level_id BIGINT NOT NULL COMMENT '级别ID',
    department_id BIGINT COMMENT '部门ID',
    group_id BIGINT COMMENT '组别ID',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE-在职, RESIGNED-离职',
    resignation_date DATE COMMENT '离职日期',
    address VARCHAR(500) COMMENT '地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_level_id (level_id),
    INDEX idx_department_id (department_id),
    INDEX idx_group_id (group_id),
    INDEX idx_employee_status (status),
    FOREIGN KEY (level_id) REFERENCES employee_level(id),
    FOREIGN KEY (department_id) REFERENCES department(id),
    FOREIGN KEY (group_id) REFERENCES employee_group(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

CREATE TABLE IF NOT EXISTS skill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '技能ID',
    name VARCHAR(100) NOT NULL UNIQUE COMMENT '技能名称',
    description TEXT COMMENT '技能描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能表';

CREATE TABLE IF NOT EXISTS employee_skill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    skill_id BIGINT NOT NULL COMMENT '技能ID',
    proficiency_level VARCHAR(20) DEFAULT 'INTERMEDIATE' COMMENT '熟练程度: BEGINNER-初级, INTERMEDIATE-中级, ADVANCED-高级',
    acquired_date DATE COMMENT '获得日期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_employee_skill (employee_id, skill_id),
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (skill_id) REFERENCES skill(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工技能关联表';

CREATE TABLE IF NOT EXISTS training (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '培训ID',
    name VARCHAR(200) NOT NULL COMMENT '培训名称',
    description TEXT COMMENT '培训描述',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    location VARCHAR(200) COMMENT '培训地点',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_training_name_start (name, start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训表';

CREATE TABLE IF NOT EXISTS employee_training (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    training_id BIGINT NOT NULL COMMENT '培训ID',
    result VARCHAR(20) DEFAULT 'PASS' COMMENT '培训结果: PASS-通过, FAIL-未通过',
    score INT COMMENT '培训成绩',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_employee_training (employee_id, training_id),
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (training_id) REFERENCES training(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工培训关联表';

CREATE TABLE IF NOT EXISTS attendance_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '类型ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '类型名称',
    description TEXT COMMENT '类型描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤类型表';

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '考勤ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    check_in_time TIME COMMENT '签到时间',
    check_out_time TIME COMMENT '签离时间',
    type_id BIGINT DEFAULT 1 COMMENT '考勤类型ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING-待确认, APPROVED-已确认, REJECTED-已拒绝',
    leave_reason TEXT COMMENT '外出/出差原因',
    approver_id BIGINT COMMENT '审批人ID',
    approve_time DATETIME COMMENT '审批时间',
    late_minutes INT DEFAULT 0 COMMENT '迟到分钟数',
    is_absent TINYINT(1) DEFAULT 0 COMMENT '是否缺勤',
    fine_amount DECIMAL(8,2) DEFAULT 0 COMMENT '罚款金额',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_employee_id_date (employee_id, attendance_date),
    INDEX idx_attendance_date (attendance_date),
    INDEX idx_attendance_status (status),
    UNIQUE KEY uk_employee_attendance_date (employee_id, attendance_date),
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (type_id) REFERENCES attendance_type(id),
    FOREIGN KEY (approver_id) REFERENCES employee(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤表';

CREATE TABLE IF NOT EXISTS salary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工资ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    salary_month DATE NOT NULL COMMENT '工资月份',
    base_salary DECIMAL(10,2) NOT NULL COMMENT '基本工资',
    bonus DECIMAL(10,2) DEFAULT 0 COMMENT '奖金',
    deduction DECIMAL(10,2) DEFAULT 0 COMMENT '扣款',
    fine DECIMAL(10,2) DEFAULT 0 COMMENT '罚款',
    net_salary DECIMAL(10,2) NOT NULL COMMENT '实发工资',
    status VARCHAR(20) DEFAULT 'CALCULATED' COMMENT '状态: CALCULATED-已计算, APPROVED-已审批, PAID-已发放',
    approver_id BIGINT COMMENT '审批人ID',
    approve_time DATETIME COMMENT '审批时间',
    paid_time DATETIME COMMENT '发放时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_employee_month (employee_id, salary_month),
    INDEX idx_employee_id (employee_id),
    INDEX idx_salary_month (salary_month),
    INDEX idx_salary_status (status),
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    FOREIGN KEY (approver_id) REFERENCES employee(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资表';

CREATE TABLE IF NOT EXISTS role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    description TEXT COMMENT '角色描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(100) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    employee_id BIGINT UNIQUE COMMENT '关联员工ID',
    enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (employee_id) REFERENCES employee(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (role_id) REFERENCES role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

INSERT IGNORE INTO department (name, description) VALUES
('技术部', '负责公司技术研发'),
('人力资源部', '负责员工管理和招聘'),
('财务部', '负责财务结算和报表'),
('市场部', '负责市场推广和销售'),
('行政部', '负责公司日常行政管理');

INSERT IGNORE INTO employee_group (name, department_id) VALUES
('研发一组', 1),
('研发二组', 1),
('招聘组', 2),
('薪酬组', 2),
('会计组', 3),
('审计组', 3),
('推广组', 4),
('销售组', 4),
('后勤组', 5);

INSERT IGNORE INTO employee_level (name, base_salary, description) VALUES
('试用员工', 3000.00, '试用期员工'),
('普通员工', 5000.00, '正式普通员工'),
('组长', 7000.00, '小组负责人'),
('部门经理', 12000.00, '部门负责人'),
('总经理', 25000.00, '公司总经理');

INSERT IGNORE INTO skill (name, description) VALUES
('Java', 'Java编程语言'),
('Python', 'Python编程语言'),
('数据库设计', '数据库设计与优化'),
('项目管理', '项目管理能力'),
('沟通协调', '沟通协调能力');

INSERT IGNORE INTO attendance_type (name, description) VALUES
('正常考勤', '正常上下班考勤'),
('外出', '因公外出'),
('出差', '出差办公'),
('请假', '请假'),
('加班', '加班');

INSERT IGNORE INTO role (name, description) VALUES
('ROLE_ADMIN', '管理员'),
('ROLE_MANAGER', '部门经理'),
('ROLE_EMPLOYEE', '普通员工');
