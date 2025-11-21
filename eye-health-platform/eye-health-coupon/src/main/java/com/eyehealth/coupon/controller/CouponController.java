package com.eyehealth.coupon.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.coupon.entity.Coupon;
import com.eyehealth.coupon.entity.UserCoupon;
import com.eyehealth.coupon.service.CouponService;
import com.eyehealth.user.service.UserService;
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
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取可领取的优惠券列表
     */
    @GetMapping("/list")
    public ResultVO<List<Coupon>> getAvailableCoupons() {
        try {
            List<Coupon> coupons = couponService.getAvailableCoupons();
            return ResultVO.success(coupons);
        } catch (Exception e) {
            return ResultVO.error("获取优惠券列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取用户优惠券列表
     */
    @GetMapping("/my")
    public ResultVO<List<UserCoupon>> getUserCoupons(@RequestParam(required = false) Integer status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        // 验证用户是否存在
        try {
            userService.getUserInfo(userId);
        } catch (Exception e) {
            return ResultVO.error("用户不存在，请重新登录");
        }
        
        try {
            List<UserCoupon> userCoupons = couponService.getUserCoupons(userId, status);
            return ResultVO.success(userCoupons);
        } catch (Exception e) {
            return ResultVO.error("获取用户优惠券列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取用户可用的优惠券（用于订单）
     */
    @GetMapping("/available")
    public ResultVO<List<UserCoupon>> getAvailableUserCoupons(@RequestParam BigDecimal amount) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        // 验证用户是否存在
        try {
            userService.getUserInfo(userId);
        } catch (Exception e) {
            return ResultVO.error("用户不存在，请重新登录");
        }
        
        try {
            List<UserCoupon> userCoupons = couponService.getAvailableUserCoupons(userId, amount);
            return ResultVO.success(userCoupons);
        } catch (Exception e) {
            return ResultVO.error("获取可用优惠券失败：" + e.getMessage());
        }
    }
    
    /**
     * 领取优惠券
     */
    @PostMapping("/receive/{couponId}")
    public ResultVO<UserCoupon> receiveCoupon(@PathVariable Long couponId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        // 验证用户是否存在
        try {
            userService.getUserInfo(userId);
        } catch (Exception e) {
            return ResultVO.error("用户不存在，请重新登录");
        }
        
        try {
            UserCoupon userCoupon = couponService.receiveCoupon(userId, couponId);
            return ResultVO.success("领取成功", userCoupon);
        } catch (Exception e) {
            return ResultVO.error("领取失败：" + e.getMessage());
        }
    }
}








