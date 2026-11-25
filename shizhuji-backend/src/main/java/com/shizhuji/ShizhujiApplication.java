package com.shizhuji;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 拾珠记电商平台 - 主启动类
 */
@SpringBootApplication
@MapperScan("com.shizhuji.mapper")
public class ShizhujiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShizhujiApplication.class, args);
    }
}