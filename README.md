# 人力资源管理系统

基于 Spring Boot 3 和 MyBatis 的人力资源后台管理系统，包含员工、部门、考勤、薪资、技能培训、用户角色与 PDF 导出等模块。

## 项目亮点

- 使用 Spring Security 完成登录认证、角色权限控制和 BCrypt 密码哈希。
- 通过 `@PreAuthorize` 对管理端接口做角色级授权，区分管理员、经理和员工。
- 采用 Controller / Service / Mapper 分层结构，持久层使用 MyBatis 与 XML 映射。
- 提供统一响应体 `ApiResponse`、全局异常处理、CSRF 防护和数据库外键约束。
- 支持考勤统计、工资计算、状态流转及 PDF 报表导出。
- 提供可重复执行的数据库初始化脚本和独立的 H2 测试配置。

本项目用于课程实践和 Java 后端实习展示，不包含真实员工数据。

## 技术栈

Java 17 · Spring Boot 3.5 · Spring Security · MyBatis · MySQL 8 · Thymeleaf · Maven

## 页面与接口文档

![登录页面](docs/screenshots/login.png)

![员工管理](docs/screenshots/employees.png)

![Swagger UI 接口文档](docs/screenshots/swagger.png)

## 模块

```text
controller/   REST 接口与页面路由
service/      员工、考勤、薪资与用户业务逻辑
mapper/       MyBatis Mapper 接口
entity/       领域实体
resources/
  mapper/     MyBatis XML
  schema.sql  可重复执行的数据表结构
  data.sql    脱敏后的演示数据
  templates/  管理页面
  static/     前端辅助脚本
```

## 本地运行

### 1. 准备 MySQL

MySQL 8 默认端口 `3306`。项目会自动创建 `hr_system` 数据库并执行幂等初始化脚本。

### 2. 配置环境变量

PowerShell：

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/hr_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的本地数据库密码"
```

Bash：

```bash
export DB_URL="jdbc:mysql://localhost:3306/hr_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true"
export DB_USERNAME="root"
export DB_PASSWORD="你的本地数据库密码"
```

敏感凭据不应写入 `application.yaml`。可参考 `.env.example` 在本机配置，但不要提交真实 `.env` 文件。

### 3. 可选：创建演示用户

默认不会自动创建弱口令账号。仅本地演示时设置：

```powershell
$env:DEMO_USER_ENABLED="true"
$env:DEMO_USER_PASSWORD="至少8位的本地演示密码"
```

启用后可用的用户名为 `admin`、`manager`、`employee`，三者使用上面设置的演示密码。

### 4. 启动

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
./mvnw spring-boot:run
```

访问 `http://localhost:8080`。

启动后可通过以下地址查看 Swagger UI 接口文档：

```text
http://localhost:8080/swagger-ui.html
```

## 测试与构建

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
```

测试配置使用 H2 内存数据库，不需要本机安装 MySQL。GitHub Actions 会自动运行同样的测试与构建。

当前包含 22 个自动化测试，覆盖员工权限与离职状态、考勤签到与缺勤处理、工资计算与发布、用户注册、角色映射、接口权限和 CSRF 校验。

## 数据初始化

- `schema.sql` 使用 `CREATE TABLE IF NOT EXISTS`，不会在每次启动时删除已有业务表。
- 演示数据使用唯一键和 `INSERT IGNORE`，可重复执行。
- 如要清空并重建数据库，应手工备份后删除 `hr_system` 数据库，再重新启动应用。

## 安全说明

- 数据库密码只从 `DB_PASSWORD` 读取。
- API 写操作启用 CSRF 校验，前端请求通过 `X-XSRF-TOKEN` 请求头携带令牌。
- 所有业务页面与接口默认要求登录，仅登录、注册和静态资源公开。
- Swagger UI 与 OpenAPI JSON 仅用于接口文档展示。
- 服务端异常日志保留详细堆栈，但接口只返回通用错误信息。

## 后续改进方向

- 为员工、薪资和考勤 Service 增加业务单元测试。
- 增加分页查询、请求 DTO 和 Bean Validation。
- 使用 Docker Compose 提供一键 MySQL 环境。
- 补充接口文档与系统截图。
