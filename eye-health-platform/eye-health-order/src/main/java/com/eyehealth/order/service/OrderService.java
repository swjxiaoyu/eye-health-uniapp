package com.eyehealth.order.service;

import com.eyehealth.order.vo.OrderVO;

import java.util.List;
import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 创建订单
     */
    OrderVO createOrder(Long userId, Map<String, Object> orderData);
    
    /**
     * 获取订单列表
     */
    Map<String, Object> getOrderList(Long userId, Integer status, Integer current, Integer size);
    
    /**
     * 获取订单详情
     */
    OrderVO getOrderDetail(Long userId, Long orderId);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long userId, Long orderId, String reason);
    
    /**
     * 确认收货
     */
    void confirmOrder(Long userId, Long orderId);
    
    /**
     * 更新订单支付状态
     */
    void updatePaymentStatus(Long userId, Long orderId, Map<String, Object> paymentData);
    
    /**
     * 获取物流跟踪信息
     */
    Map<String, Object> getLogisticsTracking(Long orderId);
}








