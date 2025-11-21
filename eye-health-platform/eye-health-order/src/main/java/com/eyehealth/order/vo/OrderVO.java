package com.eyehealth.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单VO
 */
@Data
public class OrderVO {
    
    private Long id;
    private String orderNo;
    private Long userId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer status;
    private String statusText;
    private LocalDateTime payTime;
    private LocalDateTime shipTime;
    private LocalDateTime completeTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private String remark;
    private Integer commented;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    /**
     * 订单商品列表
     */
    private List<OrderGoodsVO> goodsList;
    
    /**
     * 收货地址信息
     */
    private OrderAddressVO address;
}








