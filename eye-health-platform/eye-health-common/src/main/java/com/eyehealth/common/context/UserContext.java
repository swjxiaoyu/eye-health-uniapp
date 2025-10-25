package com.eyehealth.common.context;

/**
 * 用户上下文工具类
 * 使用ThreadLocal实现线程级别的用户信息存储
 */
public class UserContext {
    
    /**
     * 用户ID的ThreadLocal存储
     */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    
    /**
     * 用户名的ThreadLocal存储
     */
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    
    /**
     * 设置当前线程的用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }
    
    /**
     * 获取当前线程的用户ID
     */
    public static Long getUserId() {
        return USER_ID.get();
    }
    
    /**
     * 设置当前线程的用户名
     */
    public static void setUsername(String username) {
        USERNAME.set(username);
    }
    
    /**
     * 获取当前线程的用户名
     */
    public static String getUsername() {
        return USERNAME.get();
    }
    
    /**
     * 设置用户信息
     */
    public static void setUser(Long userId, String username) {
        setUserId(userId);
        setUsername(username);
    }
    
    /**
     * 清理当前线程的用户信息
     * 重要：必须在请求结束后调用，避免内存泄漏
     */
    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
    }
    
    /**
     * 检查当前线程是否有用户信息
     */
    public static boolean hasUser() {
        return getUserId() != null;
    }
    
    /**
     * 获取当前用户信息（用于调试）
     */
    public static String getCurrentUserInfo() {
        Long userId = getUserId();
        String username = getUsername();
        return String.format("User{id=%d, username='%s'}", userId, username);
    }
}
