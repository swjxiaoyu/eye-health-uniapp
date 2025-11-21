package com.eyehealth.coupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.coupon.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户优惠券Mapper
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
    
    /**
     * 根据用户ID查询用户优惠券列表
     */
    List<UserCoupon> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status);
    
    /**
     * 根据用户ID和金额查询可用优惠券
     */
    List<UserCoupon> selectAvailableByUserIdAndAmount(@Param("userId") Long userId, 
                                                       @Param("amount") java.math.BigDecimal amount);
    
    /**
     * 检查用户是否已领取该优惠券
     */
    UserCoupon selectByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);
}








