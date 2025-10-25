package com.eyehealth.coupon.service;

import com.eyehealth.coupon.vo.CouponVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService {
    
    /**
     * 获取可领取的优惠券列表
     */
    List<CouponVO> getAvailableCoupons(Long userId);
    
    /**
     * 获取用户优惠券列表
     */
    List<CouponVO> getUserCoupons(Long userId, Integer status);
    
    /**
     * 领取优惠券
     */
    CouponVO receiveCoupon(Long userId, Long couponId);
    
    /**
     * 获取用户可用的优惠券（用于订单）
     */
    List<CouponVO> getAvailableUserCoupons(Long userId, BigDecimal amount);
    
    /**
     * 使用优惠券
     */
    void useCoupon(Long userId, Long couponId, Long orderId);
}
