package com.hr.hr_system.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.hr.hr_system.mapper")
public class MyBatisConfig {
}
