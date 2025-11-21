package com.eyehealth.coupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.coupon.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券Mapper
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {
    
    /**
     * 查询可领取的优惠券列表
     */
    List<Coupon> selectAvailableCoupons();
    
    /**
     * 根据金额查询可用的优惠券
     */
    List<Coupon> selectAvailableCouponsByAmount(@Param("amount") java.math.BigDecimal amount);
}








