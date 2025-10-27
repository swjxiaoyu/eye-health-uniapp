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
}

