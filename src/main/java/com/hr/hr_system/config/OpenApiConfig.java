package com.hr.hr_system.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hrSystemOpenApi() {
        return new OpenAPI().info(new Info()
                .title("人力资源管理系统 API")
                .description("员工、部门、考勤、薪资、培训及用户权限管理接口")
                .version("1.0.0"));
    }
}
