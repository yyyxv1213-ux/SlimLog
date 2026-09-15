package com.slimlog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 轻记体重健康管理系统 后端启动类
 *
 * @author yjx
 */
@SpringBootApplication
@MapperScan("com.slimlog.mapper")
public class SlimLogApplication {

    public static void main(String[] args) {
        SpringApplication.run(SlimLogApplication.class, args);
    }
}
