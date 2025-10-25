package com.eyehealth.order.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品VO
 */
@Data
public class OrderGoodsVO {
    
    /**
     * 商品ID
     */
    private Long goodsId;
    
    /**
     * 商品名称
     */
    private String goodsName;
    
    /**
     * 商品图片
     */
    private String goodsImage;
    
    /**
     * 商品单价
     */
    private BigDecimal goodsPrice;
    
    /**
     * 购买数量
     */
    private Integer quantity;
    
    /**
     * 小计金额
     */
    private BigDecimal totalPrice;
}
