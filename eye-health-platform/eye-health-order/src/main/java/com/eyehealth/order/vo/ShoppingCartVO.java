package com.eyehealth.order.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车VO
 */
@Data
public class ShoppingCartVO {
    
    private Long id;
    private Long userId;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private BigDecimal goodsPrice;
    private Integer quantity;
}








