package com.eyehealth.order.service;

import com.eyehealth.order.dto.OrderCreateRequest;
import com.eyehealth.order.vo.OrderVO;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 创建订单
     */
    OrderVO createOrder(Long userId, OrderCreateRequest request);
    
    /**
     * 获取用户订单列表
     */
    List<OrderVO> getUserOrders(Long userId, Integer status, Integer current, Integer size);
    
    /**
     * 获取订单详情
     */
    OrderVO getOrderDetail(Long orderId);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, String reason);
    
    /**
     * 确认收货
     */
    void confirmOrder(Long orderId);
    
    /**
     * 更新订单支付状态
     */
    void updateOrderPaymentStatus(Long orderId, java.util.Map<String, Object> paymentData);
}

