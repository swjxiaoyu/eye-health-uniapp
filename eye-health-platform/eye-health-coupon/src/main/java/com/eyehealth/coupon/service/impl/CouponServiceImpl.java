package com.eyehealth.coupon.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.eyehealth.coupon.entity.Coupon;
import com.eyehealth.coupon.entity.UserCoupon;
import com.eyehealth.coupon.mapper.CouponMapper;
import com.eyehealth.coupon.service.CouponService;
import com.eyehealth.coupon.vo.CouponVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 优惠券服务实现类
 */
@Service
public class CouponServiceImpl implements CouponService {
    
    @Autowired
    private CouponMapper couponMapper;
    
    @Override
    public List<CouponVO> getAvailableCoupons(Long userId) {
        List<Coupon> coupons = couponMapper.getAvailableCoupons(userId);
        return coupons.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public List<CouponVO> getUserCoupons(Long userId, Integer status) {
        List<UserCoupon> userCoupons = couponMapper.getUserCoupons(userId, status);
        return userCoupons.stream().map(this::convertUserCouponToVO).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public CouponVO receiveCoupon(Long userId, Long couponId) {
        // 检查优惠券是否存在
        Coupon coupon = couponMapper.getCouponById(couponId);
        if (coupon == null) {
            throw new RuntimeException("优惠券不存在");
        }
        
        // 检查优惠券是否可领取
        if (coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券不可领取");
        }
        
        if (coupon.getValidStartTime().isAfter(LocalDateTime.now()) || 
            coupon.getValidEndTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("优惠券不在有效期内");
        }
        
        if (coupon.getUsedCount() >= coupon.getTotalCount()) {
            throw new RuntimeException("优惠券已领完");
        }
        
        // 检查用户是否已达到限领数量
        int receivedCount = couponMapper.checkUserReceivedCoupon(userId, couponId);
        if (receivedCount >= 1) { // 简化处理，每人限领1张
            throw new RuntimeException("已达到限领数量");
        }
        
        // 领取优惠券
        couponMapper.receiveCoupon(userId, couponId);
        couponMapper.updateUsedCount(couponId);
        
        return convertToVO(coupon);
    }
    
    @Override
    public List<CouponVO> getAvailableUserCoupons(Long userId, BigDecimal amount) {
        List<UserCoupon> userCoupons = couponMapper.getAvailableUserCoupons(userId, amount);
        return userCoupons.stream().map(this::convertUserCouponToVO).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void useCoupon(Long userId, Long couponId, Long orderId) {
        couponMapper.useCoupon(userId, couponId, orderId);
    }
    
    /**
     * 转换为VO
     */
    private CouponVO convertToVO(Coupon coupon) {
        CouponVO couponVO = new CouponVO();
        BeanUtil.copyProperties(coupon, couponVO);
        
        // 设置类型名称
        couponVO.setTypeName(getTypeName(coupon.getType()));
        
        // 格式化时间
        if (coupon.getValidStartTime() != null) {
            couponVO.setValidStartTime(coupon.getValidStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (coupon.getValidEndTime() != null) {
            couponVO.setValidEndTime(coupon.getValidEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        // 计算剩余数量
        couponVO.setRemainingCount(coupon.getTotalCount() - coupon.getUsedCount());
        
        return couponVO;
    }
    
    /**
     * 转换用户优惠券为VO
     */
    private CouponVO convertUserCouponToVO(UserCoupon userCoupon) {
        Coupon coupon = couponMapper.getCouponById(userCoupon.getCouponId());
        if (coupon == null) {
            return null;
        }
        
        CouponVO couponVO = convertToVO(coupon);
        
        // 设置用户优惠券相关信息
        couponVO.setStatus(userCoupon.getStatus());
        couponVO.setStatusName(getStatusName(userCoupon.getStatus()));
        
        if (userCoupon.getUsedTime() != null) {
            couponVO.setUsedTime(userCoupon.getUsedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        couponVO.setOrderId(userCoupon.getOrderId());
        
        return couponVO;
    }
    
    /**
     * 获取类型名称
     */
    private String getTypeName(Integer type) {
        switch (type) {
            case 1: return "满减券";
            case 2: return "折扣券";
            case 3: return "免邮券";
            default: return "未知";
        }
    }
    
    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        switch (status) {
            case 1: return "未使用";
            case 2: return "已使用";
            case 3: return "已过期";
            default: return "未知";
        }
    }
}
