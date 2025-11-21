package com.eyehealth.order.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品VO
 */
@Data
public class OrderGoodsVO {
    
    private Long id;
    private Long orderId;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private BigDecimal goodsPrice;
    private Integer quantity;
    private BigDecimal totalPrice;
}








