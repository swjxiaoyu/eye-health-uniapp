package com.eyehealth.order.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eyehealth.order.entity.Order;
import com.eyehealth.order.entity.OrderGoods;
import com.eyehealth.order.mapper.OrderMapper;
import com.eyehealth.order.mapper.OrderGoodsMapper;
import com.eyehealth.order.service.OrderService;
import com.eyehealth.order.vo.OrderAddressVO;
import com.eyehealth.order.vo.OrderGoodsVO;
import com.eyehealth.order.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderGoodsMapper orderGoodsMapper;
    
    // 订单状态常量
    private static final Integer STATUS_PENDING_PAY = 1;  // 待支付
    private static final Integer STATUS_PAID = 2;         // 已支付
    private static final Integer STATUS_SHIPPED = 3;      // 已发货
    private static final Integer STATUS_COMPLETED = 4;    // 已完成
    private static final Integer STATUS_CANCELLED = 5;    // 已取消
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, Map<String, Object> orderData) {
        // 生成订单号
        String orderNo = "ORDER" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 8).toUpperCase();
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        
        // 解析订单数据
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) orderData.get("items");
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        // 计算总金额
        for (Map<String, Object> item : items) {
            BigDecimal price = new BigDecimal(item.get("goodsPrice").toString());
            Integer quantity = Integer.parseInt(item.get("quantity").toString());
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(quantity)));
        }
        
        BigDecimal discountAmount = orderData.get("discountAmount") != null ? 
            new BigDecimal(orderData.get("discountAmount").toString()) : BigDecimal.ZERO;
        BigDecimal payAmount = totalAmount.subtract(discountAmount);
        
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setStatus(STATUS_PENDING_PAY);
        order.setRemark(orderData.get("remark") != null ? orderData.get("remark").toString() : null);
        order.setCommented(0);
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        order.setDeleted(0);
        
        orderMapper.insert(order);
        
        // 创建订单商品
        for (Map<String, Object> item : items) {
            OrderGoods orderGoods = new OrderGoods();
            orderGoods.setOrderId(order.getId());
            orderGoods.setGoodsId(Long.parseLong(item.get("goodsId").toString()));
            orderGoods.setGoodsName(item.get("goodsName").toString());
            orderGoods.setGoodsImage(item.get("goodsImage") != null ? item.get("goodsImage").toString() : null);
            orderGoods.setGoodsPrice(new BigDecimal(item.get("goodsPrice").toString()));
            orderGoods.setQuantity(Integer.parseInt(item.get("quantity").toString()));
            orderGoods.setTotalPrice(orderGoods.getGoodsPrice().multiply(new BigDecimal(orderGoods.getQuantity())));
            orderGoods.setCreatedTime(LocalDateTime.now());
            orderGoodsMapper.insert(orderGoods);
        }
        
        return convertToVO(order);
    }
    
    @Override
    public Map<String, Object> getOrderList(Long userId, Integer status, Integer current, Integer size) {
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        int offset = (current - 1) * size;
        
        List<Order> orders = orderMapper.selectOrderListByUserId(userId, status, offset, size);
        Long total = orderMapper.countOrderByUserId(userId, status);
        
        List<OrderVO> orderList = orders.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", orderList);
        result.put("total", total);
        result.put("current", current);
        result.put("size", size);
        
        return result;
    }
    
    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在或无权限访问");
        }
        
        OrderVO orderVO = convertToVO(order);
        
        // 查询订单商品
        List<OrderGoods> orderGoodsList = orderGoodsMapper.selectByOrderId(orderId);
        List<OrderGoodsVO> goodsVOList = orderGoodsList.stream()
                .map(this::convertGoodsToVO)
                .collect(Collectors.toList());
        orderVO.setGoodsList(goodsVOList);
        
        return orderVO;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在或无权限操作");
        }
        
        if (!STATUS_PENDING_PAY.equals(order.getStatus())) {
            throw new RuntimeException("只有待支付订单可以取消");
        }
        
        order.setStatus(STATUS_CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        order.setUpdatedTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在或无权限操作");
        }
        
        if (!STATUS_SHIPPED.equals(order.getStatus())) {
            throw new RuntimeException("只有已发货订单可以确认收货");
        }
        
        order.setStatus(STATUS_COMPLETED);
        order.setCompleteTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePaymentStatus(Long userId, Long orderId, Map<String, Object> paymentData) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在或无权限操作");
        }
        
        if (!STATUS_PENDING_PAY.equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        
        order.setStatus(STATUS_PAID);
        order.setPayTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    @Override
    public Map<String, Object> getLogisticsTracking(Long orderId) {
        // TODO: 实现物流跟踪逻辑
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("trackingNumber", "");
        result.put("logisticsCompany", "");
        result.put("status", "");
        result.put("details", new ArrayList<>());
        return result;
    }
    
    /**
     * 转换为VO
     */
    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(getStatusText(order.getStatus()));
        return vo;
    }
    
    /**
     * 转换订单商品为VO
     */
    private OrderGoodsVO convertGoodsToVO(OrderGoods orderGoods) {
        OrderGoodsVO vo = new OrderGoodsVO();
        BeanUtils.copyProperties(orderGoods, vo);
        return vo;
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 1: return "待支付";
            case 2: return "已支付";
            case 3: return "已发货";
            case 4: return "已完成";
            case 5: return "已取消";
            default: return "未知";
        }
    }
}








