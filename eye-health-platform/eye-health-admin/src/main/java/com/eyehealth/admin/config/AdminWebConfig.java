package com.eyehealth.admin.config;

import com.eyehealth.admin.interceptor.AdminInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 后台管理Web配置
 * 注册后台管理专用拦截器
 */
@Configuration
public class AdminWebConfig implements WebMvcConfigurer {
    
    @Autowired
    private AdminInterceptor adminInterceptor;
    
    /**
     * 注册后台管理拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**") // 只拦截后台管理接口
                .excludePathPatterns(
                    "/api/admin/auth/login",    // 排除登录接口
                    "/api/admin/auth/register", // 排除注册接口
                    "/error",
                    "/favicon.ico"
                );
    }
}

