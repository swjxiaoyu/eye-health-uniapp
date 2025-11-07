package com.eyehealth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * Eye Health Platform 主启动类
 * 全球去中心化眼健康平台
 *
 * @author EyeHealth Team
 * @version 1.0.0
 */
@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@ComponentScan(basePackages = {
        "com.eyehealth.user",
        "com.eyehealth.goods",
        "com.eyehealth.order",
        "com.eyehealth.health",
        "com.eyehealth.coupon",
        "com.eyehealth.ai",
        "com.eyehealth.common", "com.eyehealth.upload",
        "com.eyehealth.admin",
})
@MapperScan(basePackages = {
        "com.eyehealth.user.mapper",
        "com.eyehealth.goods.mapper",
        "com.eyehealth.order.mapper",
        "com.eyehealth.health.mapper",
        "com.eyehealth.coupon.mapper",
        "com.eyehealth.ai.mapper",
        "com.eyehealth.admin.mapper",
        "com.eyehealth.trace.mapper",
        "com.eyehealth.wallet.mapper"
})
public class EyeHealthApplication {

    public static void main(String[] args) {
        SpringApplication.run(EyeHealthApplication.class, args);
        System.out.println("=================================");
        System.out.println("Eye Health Platform Started!");
        System.out.println("全球去中心化眼健康平台启动成功!");
        System.out.println("Spring Security已禁用");
        System.out.println("=================================");
    }
}
