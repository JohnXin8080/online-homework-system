package com.jxust.onlinehw;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 计算机学科在线作业系统启动类
 */
@SpringBootApplication
@MapperScan("com.jxust.onlinehw.mapper")
public class OnlineHomeworkApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineHomeworkApplication.class, args);
    }
}
