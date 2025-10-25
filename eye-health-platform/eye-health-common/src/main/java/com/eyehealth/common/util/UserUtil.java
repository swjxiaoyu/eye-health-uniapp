package com.eyehealth.common.util;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;

/**
 * 用户工具类
 * 提供便捷的用户信息获取方法
 */
public class UserUtil {
    
    /**
     * 获取当前用户ID，如果未登录则返回错误结果
     */
    public static ResultVO<Long> getCurrentUserIdOrError() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        return ResultVO.success(userId);
    }
    
    /**
     * 获取当前用户ID，如果未登录则抛出异常
     */
    public static Long getCurrentUserIdOrThrow() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录或登录已过期");
        }
        return userId;
    }
    
    /**
     * 获取当前用户ID，如果未登录则返回null
     */
    public static Long getCurrentUserIdOrNull() {
        return UserContext.getUserId();
    }
    
    /**
     * 检查当前用户是否已登录
     */
    public static boolean isLoggedIn() {
        return UserContext.hasUser();
    }
    
    /**
     * 获取当前用户名
     */
    public static String getCurrentUsername() {
        return UserContext.getUsername();
    }
    
    /**
     * 获取当前用户信息（用于日志）
     */
    public static String getCurrentUserInfo() {
        return UserContext.getCurrentUserInfo();
    }
}
