package com.eyehealth.order.service.impl;

import com.eyehealth.order.dto.OrderCreateRequest;
import com.eyehealth.order.entity.Order;
import com.eyehealth.order.entity.OrderGoods;
import com.eyehealth.order.mapper.OrderGoodsMapper;
import com.eyehealth.order.mapper.OrderMapper;
import com.eyehealth.order.service.OrderService;
import com.eyehealth.order.vo.OrderVO;
import com.eyehealth.order.vo.OrderGoodsVO;
import com.eyehealth.order.vo.OrderAddressVO;
import com.eyehealth.goods.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderGoodsMapper orderGoodsMapper;
    
    @Autowired
    private GoodsService goodsService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, OrderCreateRequest request) {
        // 1. 验证请求数据
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("订单商品不能为空");
        }
        
        if (request.getAddress() == null) {
            throw new RuntimeException("收货地址不能为空");
        }
        
        // 2. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setStatus(1); // 待支付
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        order.setDeleted(0);
        
        // 3. 设置订单金额
        order.setTotalAmount(request.getTotalAmount() != null ? request.getTotalAmount() : BigDecimal.ZERO);
        order.setDiscountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO);
        order.setPayAmount(request.getPayAmount() != null ? request.getPayAmount() : request.getTotalAmount());
        order.setRemark(request.getRemark());
        
        // 4. 插入订单
        orderMapper.insert(order);
        System.out.println("插入订单后，订单ID: " + order.getId());
        
        // 5. 创建订单商品
        List<OrderGoods> orderGoodsList = new ArrayList<>();
        for (OrderCreateRequest.OrderItem item : request.getItems()) {
            OrderGoods orderGoods = new OrderGoods();
            orderGoods.setOrderId(order.getId());
            orderGoods.setGoodsId(item.getProductId());
            orderGoods.setGoodsName(item.getName());
            orderGoods.setGoodsImage(item.getImage());
            orderGoods.setGoodsPrice(item.getPrice());
            orderGoods.setQuantity(item.getQuantity());
            orderGoods.setTotalPrice(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderGoods.setCreatedTime(LocalDateTime.now());
            
            orderGoodsList.add(orderGoods);
        }
        
        // 6. 批量插入订单商品
        orderGoodsMapper.insertBatch(orderGoodsList);
        
        // 7. 更新商品销量
        updateGoodsSales(orderGoodsList);
        
        // 8. 创建地址VO
        OrderAddressVO addressVO = new OrderAddressVO();
        addressVO.setId(request.getAddress().getId());
        addressVO.setName(request.getAddress().getName());
        addressVO.setPhone(request.getAddress().getPhone());
        addressVO.setProvince(request.getAddress().getProvince());
        addressVO.setCity(request.getAddress().getCity());
        addressVO.setDistrict(request.getAddress().getDistrict());
        addressVO.setAddress(request.getAddress().getAddress());
        addressVO.setIsDefault(request.getAddress().getIsDefault());
        
        // 8. 返回订单VO
        OrderVO result = convertToOrderVO(order, orderGoodsList, addressVO);
        System.out.println("返回的OrderVO ID: " + result.getId());
        return result;
    }
    
    @Override
    public List<OrderVO> getUserOrders(Long userId, Integer status, Integer current, Integer size) {
        // 设置默认值
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        int offset = (current - 1) * size;
        List<Order> orders = orderMapper.selectByUserId(userId, status, offset, size);
        
        List<OrderVO> orderVOList = new ArrayList<>();
        for (Order order : orders) {
            // 获取订单商品
            List<OrderGoods> orderGoodsList = orderGoodsMapper.selectByOrderId(order.getId());
            
            OrderVO orderVO = convertToOrderVO(order, orderGoodsList, null);
            orderVOList.add(orderVO);
        }
        
        return orderVOList;
    }
    
    @Override
    public OrderVO getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }
        
        // 获取订单商品
        List<OrderGoods> orderGoodsList = orderGoodsMapper.selectByOrderId(orderId);
        
        return convertToOrderVO(order, orderGoodsList, null);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不允许取消");
        }
        
        // 更新订单状态
        order.setStatus(5); // 已取消
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        order.setUpdatedTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getStatus() != 3) {
            throw new RuntimeException("订单状态不允许确认收货");
        }
        
        // 更新订单状态
        order.setStatus(4); // 已完成
        order.setCompleteTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORDER" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 转换为OrderVO
     */
    private OrderVO convertToOrderVO(Order order, List<OrderGoods> orderGoodsList, OrderAddressVO addressVO) {
        OrderVO orderVO = new OrderVO();
        orderVO.setId(order.getId());
        orderVO.setOrderNo(order.getOrderNo());
        orderVO.setUserId(order.getUserId());
        orderVO.setTotalAmount(order.getTotalAmount());
        orderVO.setDiscountAmount(order.getDiscountAmount());
        orderVO.setPayAmount(order.getPayAmount());
        orderVO.setStatus(order.getStatus());
        orderVO.setStatusDesc(getStatusDesc(order.getStatus()));
        orderVO.setPayTime(order.getPayTime());
        orderVO.setShipTime(order.getShipTime());
        orderVO.setCompleteTime(order.getCompleteTime());
        orderVO.setCancelTime(order.getCancelTime());
        orderVO.setCancelReason(order.getCancelReason());
        orderVO.setRemark(order.getRemark());
        orderVO.setCreatedTime(order.getCreatedTime());
        
        // 设置订单商品
        List<OrderGoodsVO> orderGoodsVOList = new ArrayList<>();
        for (OrderGoods orderGoods : orderGoodsList) {
            OrderGoodsVO goodsVO = new OrderGoodsVO();
            goodsVO.setGoodsId(orderGoods.getGoodsId());
            goodsVO.setGoodsName(orderGoods.getGoodsName());
            goodsVO.setGoodsImage(orderGoods.getGoodsImage());
            goodsVO.setGoodsPrice(orderGoods.getGoodsPrice());
            goodsVO.setQuantity(orderGoods.getQuantity());
            goodsVO.setTotalPrice(orderGoods.getTotalPrice());
            orderGoodsVOList.add(goodsVO);
        }
        orderVO.setOrderGoods(orderGoodsVOList);
        
        // 设置收货地址
        if (addressVO != null) {
            orderVO.setAddress(addressVO);
        }
        
        return orderVO;
    }
    
    /**
     * 更新商品销量
     */
    private void updateGoodsSales(List<OrderGoods> orderGoodsList) {
        try {
            for (OrderGoods orderGoods : orderGoodsList) {
                // 调用商品服务更新销量
                goodsService.updateSales(orderGoods.getGoodsId(), orderGoods.getQuantity());
                System.out.println("更新商品销量成功 - 商品ID: " + orderGoods.getGoodsId() + 
                                 ", 销量: " + orderGoods.getQuantity());
            }
        } catch (Exception e) {
            System.err.println("更新商品销量失败: " + e.getMessage());
            // 销量更新失败不影响订单创建
        }
    }
    
    /**
     * 获取订单状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知状态";
        }
        
        switch (status) {
            case 1:
                return "待支付";
            case 2:
                return "已支付";
            case 3:
                return "已发货";
            case 4:
                return "已完成";
            case 5:
                return "已取消";
            default:
                return "未知状态";
        }
    }
}

