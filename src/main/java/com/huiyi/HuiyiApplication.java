package com.huiyi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.huiyi.mapper")
public class HuiyiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HuiyiApplication.class, args);
        System.out.println("========================================");
        System.out.println("  慧医数字医疗应用系统启动成功！");
        System.out.println("  API 文档: http://localhost:8088/doc.html");
        System.out.println("========================================");
    }
}
