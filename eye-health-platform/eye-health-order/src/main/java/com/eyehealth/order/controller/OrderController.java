package com.eyehealth.order.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.order.service.OrderService;
import com.eyehealth.order.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 创建订单
     */
    @PostMapping("/create")
    public ResultVO<OrderVO> createOrder(@RequestBody Map<String, Object> orderData) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            OrderVO order = orderService.createOrder(userId, orderData);
            return ResultVO.success("订单创建成功", order);
        } catch (Exception e) {
            return ResultVO.error("创建订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单列表
     */
    @GetMapping("/list")
    public ResultVO<Map<String, Object>> getOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            Map<String, Object> result = orderService.getOrderList(userId, status, current, size);
            return ResultVO.success(result);
        } catch (Exception e) {
            return ResultVO.error("获取订单列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public ResultVO<OrderVO> getOrderDetail(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            OrderVO order = orderService.getOrderDetail(userId, orderId);
            return ResultVO.success(order);
        } catch (Exception e) {
            return ResultVO.error("获取订单详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 取消订单
     */
    @PutMapping("/{orderId}/cancel")
    public ResultVO<Void> cancelOrder(
            @PathVariable Long orderId,
            @RequestParam(required = false) String reason) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            orderService.cancelOrder(userId, orderId, reason != null ? reason : "用户取消");
            return ResultVO.success("订单取消成功");
        } catch (Exception e) {
            return ResultVO.error("取消订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 确认收货
     */
    @PutMapping("/{orderId}/confirm")
    public ResultVO<Void> confirmOrder(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            orderService.confirmOrder(userId, orderId);
            return ResultVO.success("确认收货成功");
        } catch (Exception e) {
            return ResultVO.error("确认收货失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新订单支付状态
     */
    @PutMapping("/{orderId}/payment-status")
    public ResultVO<Void> updatePaymentStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> paymentData) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            orderService.updatePaymentStatus(userId, orderId, paymentData);
            return ResultVO.success("支付状态更新成功");
        } catch (Exception e) {
            return ResultVO.error("更新支付状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取物流跟踪信息
     */
    @GetMapping("/{orderId}/logistics")
    public ResultVO<Map<String, Object>> getLogisticsTracking(@PathVariable Long orderId) {
        try {
            Map<String, Object> logistics = orderService.getLogisticsTracking(orderId);
            return ResultVO.success(logistics);
        } catch (Exception e) {
            return ResultVO.error("获取物流信息失败：" + e.getMessage());
        }
    }
}








