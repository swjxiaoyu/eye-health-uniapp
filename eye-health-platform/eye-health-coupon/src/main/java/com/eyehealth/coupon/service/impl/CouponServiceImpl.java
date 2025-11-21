package com.eyehealth.coupon.service.impl;

import com.eyehealth.coupon.entity.Coupon;
import com.eyehealth.coupon.entity.UserCoupon;
import com.eyehealth.coupon.mapper.CouponMapper;
import com.eyehealth.coupon.mapper.UserCouponMapper;
import com.eyehealth.coupon.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 优惠券服务实现类
 */
@Service
public class CouponServiceImpl implements CouponService {
    
    @Autowired
    private CouponMapper couponMapper;
    
    @Autowired
    private UserCouponMapper userCouponMapper;
    
    @Override
    public List<Coupon> getAvailableCoupons() {
        return couponMapper.selectAvailableCoupons();
    }
    
    @Override
    public List<UserCoupon> getUserCoupons(Long userId, Integer status) {
        return userCouponMapper.selectByUserId(userId, status);
    }
    
    @Override
    public List<UserCoupon> getAvailableUserCoupons(Long userId, BigDecimal amount) {
        return userCouponMapper.selectAvailableByUserIdAndAmount(userId, amount);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserCoupon receiveCoupon(Long userId, Long couponId) {
        // 检查是否已领取
        UserCoupon existing = userCouponMapper.selectByUserIdAndCouponId(userId, couponId);
        if (existing != null) {
            throw new RuntimeException("您已领取过该优惠券");
        }
        
        // 查询优惠券信息
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new RuntimeException("优惠券不存在");
        }
        
        // 检查优惠券状态
        if (coupon.getStatus() == null || coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券已禁用");
        }
        
        // 检查是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getValidStartTime()) || now.isAfter(coupon.getValidEndTime())) {
            throw new RuntimeException("优惠券不在有效期内");
        }
        
        // 检查是否还有剩余
        if (coupon.getUsedCount() >= coupon.getTotalCount()) {
            throw new RuntimeException("优惠券已领完");
        }
        
        // 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(1); // 未使用
        userCoupon.setCreatedTime(LocalDateTime.now());
        userCoupon.setUpdatedTime(LocalDateTime.now());
        userCoupon.setDeleted(0);
        userCouponMapper.insert(userCoupon);
        
        // 更新优惠券已使用数量
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        coupon.setUpdatedTime(LocalDateTime.now());
        couponMapper.updateById(coupon);
        
        return userCoupon;
    }
}

