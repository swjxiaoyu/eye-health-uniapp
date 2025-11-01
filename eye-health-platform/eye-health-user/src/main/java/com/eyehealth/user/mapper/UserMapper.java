package com.eyehealth.user.mapper;

import com.eyehealth.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 插入用户
     */
    int insert(User user);
    
    /**
     * 根据ID查询用户
     */
    User selectById(@Param("id") Long id);
    
    /**
     * 根据ID更新用户
     */
    int updateById(User user);
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查询用户
     */
    User findByEmail(@Param("email") String email);
    
    /**
     * 根据手机号查询用户
     */
    User findByPhone(@Param("phone") String phone);
    
    /**
     * 根据钱包地址查询用户
     */
    User findByWalletAddress(@Param("walletAddress") String walletAddress);
    
    /**
     * 获取用户健康档案数量
     */
    int getHealthRecordCount(@Param("userId") Long userId);
    
    /**
     * 获取用户订单数量
     */
    int getOrderCount(@Param("userId") Long userId);
    
    /**
     * 获取用户收藏商品数量
     */
    int getFavoriteCount(@Param("userId") Long userId);
    
    /**
     * 获取用户优惠券数量
     */
    int getCouponCount(@Param("userId") Long userId);

    /**
     * 管理端 - 关键字搜索用户（用户名/邮箱/手机号），分页
     */
    java.util.List<User> searchUsers(@Param("keyword") String keyword,
                                     @Param("offset") int offset,
                                     @Param("size") int size);

    /**
     * 管理端 - 用户总数（含关键字）
     */
    int countUsers(@Param("keyword") String keyword);

    /**
     * 管理端 - 更新用户状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 管理端 - 全量用户总数
     */
    int countAll();
    
    /**
     * 今日新增用户数
     */
    int countTodayUsers();
    
    /**
     * 用户增长趋势（近N天）
     */
    java.util.List<java.util.Map<String, Object>> selectDailyUserStats(@Param("days") int days);
}

