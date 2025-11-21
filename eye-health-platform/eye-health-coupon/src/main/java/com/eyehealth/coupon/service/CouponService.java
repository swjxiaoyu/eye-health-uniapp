package com.eyehealth.coupon.service;

import com.eyehealth.coupon.entity.Coupon;
import com.eyehealth.coupon.entity.UserCoupon;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService {
    
    /**
     * 获取可领取的优惠券列表
     */
    List<Coupon> getAvailableCoupons();
    
    /**
     * 获取用户优惠券列表
     */
    List<UserCoupon> getUserCoupons(Long userId, Integer status);
    
    /**
     * 获取用户可用的优惠券（用于订单）
     */
    List<UserCoupon> getAvailableUserCoupons(Long userId, BigDecimal amount);
    
    /**
     * 领取优惠券
     */
    UserCoupon receiveCoupon(Long userId, Long couponId);
}








