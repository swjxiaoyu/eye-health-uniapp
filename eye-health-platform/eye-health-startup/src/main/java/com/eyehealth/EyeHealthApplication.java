package com.eyehealth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Eye Health Platform 主启动类
 * 全球去中心化眼健康平台
 * 
 * @author EyeHealth Team
 * @version 1.0.0
 */
@SpringBootApplication
public class EyeHealthApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EyeHealthApplication.class, args);
        System.out.println("=================================");
        System.out.println("Eye Health Platform Started!");
        System.out.println("全球去中心化眼健康平台启动成功!");
        System.out.println("=================================");
    }
}
