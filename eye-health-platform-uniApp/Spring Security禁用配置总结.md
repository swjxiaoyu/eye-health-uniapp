# Spring Security 禁用配置总结

## 🚨 问题描述

前端登录请求返回401错误，这是因为后端启用了Spring Security身份认证拦截。

## ✅ 解决方案

### 1. **移除认证模块依赖**

#### 更新启动模块pom.xml
```xml
<!-- 认证模块 - 暂时移除Spring Security -->
<!-- <dependency>
    <groupId>com.eyehealth</groupId>
    <artifactId>eye-health-auth</artifactId>
    <version>1.0.0</version>
</dependency> -->
```

### 2. **排除Spring Security自动配置**

#### 更新启动类
```java
@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@ComponentScan(basePackages = {"com.eyehealth"})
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
```

### 3. **恢复数据库配置**

#### 更新application.yml
```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  profiles:
    active: dev
  application:
    name: eye-health-platform
  
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/eye_health_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
    
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
    timeout: 5000ms
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  mapper-locations: classpath*:mapper/**/*.xml

logging:
  level:
    com.eyehealth: debug
    org.springframework: info

# 安全配置
security:
  enabled: false  # 禁用Spring Security
```

### 4. **简化用户控制器**

#### 更新获取用户信息方法
```java
/**
 * 获取用户信息
 */
@GetMapping("/info")
public ResultVO<UserVO> getUserInfo(@RequestHeader(value = "userId", required = false) Long userId) {
    // 暂时使用测试用户ID，后续可以添加token解析逻辑
    if (userId == null) {
        userId = 1L; // 使用测试用户ID
    }
    UserVO userVO = userService.getUserInfo(userId);
    return ResultVO.success(userVO);
}
```

## 🔧 修改的文件

### 1. **eye-health-startup/pom.xml**
- ✅ 注释掉认证模块依赖

### 2. **EyeHealthApplication.java**
- ✅ 排除Spring Security自动配置
- ✅ 添加组件扫描配置

### 3. **application.yml**
- ✅ 恢复完整的Spring配置
- ✅ 添加数据库连接配置
- ✅ 添加Redis配置
- ✅ 添加安全配置开关

### 4. **UserController.java**
- ✅ 简化获取用户信息方法
- ✅ 移除强制userId参数要求

## 🚀 启动步骤

### 1. **重新编译项目**
```bash
cd eye-health-platform
mvn clean compile
```

### 2. **启动应用**
```bash
mvn spring-boot:run -pl eye-health-startup
```

### 3. **验证启动**
启动成功后应该看到：
```
=================================
Eye Health Platform Started!
全球去中心化眼健康平台启动成功!
Spring Security已禁用
=================================
```

## 🎯 测试API

### 1. **测试登录接口**
```bash
curl -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}' \
  http://localhost:8080/api/user/login
```

### 2. **测试获取用户信息**
```bash
curl -X GET \
  http://localhost:8080/api/user/info
```

### 3. **测试注册接口**
```bash
curl -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","password":"123456","confirmPassword":"123456","captcha":"1234"}' \
  http://localhost:8080/api/user/register
```

## 📝 注意事项

### 1. **安全性**
- ⚠️ 当前配置移除了所有安全认证
- ⚠️ 仅适用于开发和测试环境
- ⚠️ 生产环境需要重新启用安全配置

### 2. **后续优化**
- 🔄 可以添加简单的Token验证
- 🔄 可以添加基本的权限控制
- 🔄 可以添加请求频率限制

### 3. **数据库要求**
- ✅ 确保MySQL服务正在运行
- ✅ 确保数据库`eye_health_platform`存在
- ✅ 确保用户名密码正确

## 🎉 预期结果

禁用Spring Security后：
- ✅ 登录接口应该返回200状态码
- ✅ 不再出现401未授权错误
- ✅ 前端可以正常调用后端API
- ✅ 用户注册和登录功能正常工作

现在重启后端服务，登录功能应该可以正常工作了！
