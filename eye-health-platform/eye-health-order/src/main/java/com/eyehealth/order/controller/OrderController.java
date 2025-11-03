package com.eyehealth.order.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.order.dto.OrderCreateRequest;
import com.eyehealth.order.service.OrderService;
import com.eyehealth.order.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResultVO<OrderVO> createOrder(@RequestBody OrderCreateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        OrderVO orderVO = orderService.createOrder(userId, request);
        return ResultVO.success("订单创建成功", orderVO);
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/list")
    public ResultVO<List<OrderVO>> getUserOrders(@RequestParam(required = false) Integer status,
                                                 @RequestParam(defaultValue = "1") Integer current,
                                                 @RequestParam(defaultValue = "10") Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<OrderVO> orders = orderService.getUserOrders(userId, status, current, size);
        return ResultVO.success(orders);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public ResultVO<OrderVO> getOrderDetail(@PathVariable Long orderId) {
        OrderVO orderVO = orderService.getOrderDetail(orderId);
        return ResultVO.success(orderVO);
    }

    /**
     * 取消订单
     */
    @PutMapping("/{orderId}/cancel")
    public ResultVO<Void> cancelOrder(@PathVariable Long orderId,
                                      @RequestParam String reason) {
        orderService.cancelOrder(orderId, reason);
        return ResultVO.success("订单已取消");
    }

    /**
     * 确认收货
     */
    @PutMapping("/{orderId}/confirm")
    public ResultVO<Void> confirmOrder(@PathVariable Long orderId) {
        orderService.confirmOrder(orderId);
        return ResultVO.success("确认收货成功");
    }

    /**
     * 更新订单支付状态
     */
    @PutMapping("/{orderId}/payment-status")
    public ResultVO<Void> updateOrderPaymentStatus(@PathVariable Long orderId,
                                                   @RequestBody java.util.Map<String, Object> paymentData) {
        orderService.updateOrderPaymentStatus(orderId, paymentData);
        return ResultVO.success("订单支付状态更新成功");
    }
}




