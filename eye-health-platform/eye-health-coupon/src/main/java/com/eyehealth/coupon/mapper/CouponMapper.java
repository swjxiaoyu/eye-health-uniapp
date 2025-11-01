package com.eyehealth.coupon.mapper;

import com.eyehealth.coupon.entity.Coupon;
import com.eyehealth.coupon.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券Mapper接口
 */
@Mapper
public interface CouponMapper {
    
    /**
     * 获取可领取的优惠券列表
     */
    List<Coupon> getAvailableCoupons(@Param("userId") Long userId);
    
    /**
     * 获取用户优惠券列表
     */
    List<UserCoupon> getUserCoupons(@Param("userId") Long userId, @Param("status") Integer status);
    
    /**
     * 根据ID获取优惠券
     */
    Coupon getCouponById(@Param("id") Long id);
    
    /**
     * 领取优惠券
     */
    int receiveCoupon(@Param("userId") Long userId, @Param("couponId") Long couponId);
    
    /**
     * 使用优惠券
     */
    int useCoupon(@Param("userId") Long userId, @Param("couponId") Long couponId, @Param("orderId") Long orderId);
    
    /**
     * 获取用户可用的优惠券（用于订单）
     */
    List<UserCoupon> getAvailableUserCoupons(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);
    
    /**
     * 检查用户是否已领取优惠券
     */
    int checkUserReceivedCoupon(@Param("userId") Long userId, @Param("couponId") Long couponId);
    
    /**
     * 更新优惠券已使用数量
     */
    int updateUsedCount(@Param("couponId") Long couponId);

    /**
     * 管理端：分页查询优惠券
     */
    List<Coupon> selectPage(@Param("type") Integer type,
                            @Param("status") Integer status,
                            @Param("keyword") String keyword,
                            @Param("offset") int offset,
                            @Param("size") int size);

    /**
     * 管理端：统计总数
     */
    int count(@Param("type") Integer type, @Param("status") Integer status, @Param("keyword") String keyword);

    /** 管理端：新增/更新/删除/详情 */
    int insert(Coupon coupon);
    int updateById(Coupon coupon);
    int deleteById(@Param("id") Long id);
    Coupon selectById(@Param("id") Long id);
    
    /**
     * 今日发放的优惠券数（用户领取数）
     */
    int countTodayIssued();
}
