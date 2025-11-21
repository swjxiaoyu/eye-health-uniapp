package com.eyehealth.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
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
     * 搜索用户（管理端）
     */
    List<User> searchUsers(@Param("keyword") String keyword, 
                          @Param("offset") Integer offset, 
                          @Param("size") Integer size);
    
    /**
     * 统计用户数量（管理端）
     */
    int countUsers(@Param("keyword") String keyword);
}








