package com.eyehealth.coupon.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.coupon.service.CouponService;
import com.eyehealth.coupon.vo.CouponVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券控制器
 */
@RestController
@RequestMapping("/coupon")
public class CouponController {
    
    @Autowired
    private CouponService couponService;
    
    /**
     * 获取可领取的优惠券列表
     */
    @GetMapping("/list")
    public ResultVO<List<CouponVO>> getAvailableCoupons() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<CouponVO> coupons = couponService.getAvailableCoupons(userId);
        return ResultVO.success(coupons);
    }
    
    /**
     * 获取用户优惠券列表
     */
    @GetMapping("/my")
    public ResultVO<List<CouponVO>> getUserCoupons(@RequestParam(required = false) Integer status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<CouponVO> coupons = couponService.getUserCoupons(userId, status);
        return ResultVO.success(coupons);
    }
    
    /**
     * 获取用户可用的优惠券（用于订单）
     */
    @GetMapping("/available")
    public ResultVO<List<CouponVO>> getAvailableUserCoupons(@RequestParam BigDecimal amount) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<CouponVO> coupons = couponService.getAvailableUserCoupons(userId, amount);
        return ResultVO.success(coupons);
    }
    
    /**
     * 领取优惠券
     */
    @PostMapping("/receive/{id}")
    public ResultVO<CouponVO> receiveCoupon(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        try {
            CouponVO coupon = couponService.receiveCoupon(userId, id);
            return ResultVO.success("领取成功", coupon);
        } catch (RuntimeException e) {
            return ResultVO.error(e.getMessage());
        }
    }
}
