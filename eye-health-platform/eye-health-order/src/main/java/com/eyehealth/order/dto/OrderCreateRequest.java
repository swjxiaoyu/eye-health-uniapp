package com.eyehealth.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单请求DTO
 */
@Data
public class OrderCreateRequest {
    
    /**
     * 订单商品列表
     */
    private List<OrderItem> items;
    
    /**
     * 收货地址
     */
    private OrderAddress address;
    
    /**
     * 优惠券信息
     */
    private OrderCoupon coupon;
    
    /**
     * 订单备注
     */
    private String remark;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 运费
     */
    private BigDecimal shippingFee;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    /**
     * 实付金额
     */
    private BigDecimal payAmount;
    
    /**
     * 订单商品项
     */
    @Data
    public static class OrderItem {
        private Long productId;
        private String name;
        private BigDecimal price;
        private Integer quantity;
        private String image;
        private Object specs;
    }
    
    /**
     * 订单地址
     */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrderAddress {
        private Long id;
        private String name;
        private String phone;
        private String province;
        private String city;
        private String district;
        private String address;
        private Integer isDefault;
        // 添加 createdTime 字段以兼容前端数据
        private String createdTime;
    }
    
    /**
     * 订单优惠券
     */
    @Data
    public static class OrderCoupon {
        private Long id;
        private String name;
        private BigDecimal discount;
        private BigDecimal minAmount;
    }
}
