package com.cdut.healthdatabackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder; // 新增导入
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer; // 新增导入

@SpringBootApplication
public class HealthDataBackendApplication extends SpringBootServletInitializer{//添加为extend
    public static void main(String[] args) {
        SpringApplication.run(HealthDataBackendApplication.class, args);
    }
    // ↓↓↓ 新增下面的方法 ↓↓↓
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(HealthDataBackendApplication.class);
    }
}