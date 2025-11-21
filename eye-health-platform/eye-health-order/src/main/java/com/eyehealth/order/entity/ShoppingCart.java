package com.eyehealth.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 购物车实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shopping_cart")
public class ShoppingCart extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 商品ID
     */
    private Long goodsId;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 商品名称（关联查询字段，不映射到数据库）
     */
    private transient String goodsName;
    
    /**
     * 商品价格（关联查询字段，不映射到数据库）
     */
    private transient java.math.BigDecimal goodsPrice;
    
    /**
     * 商品图片（关联查询字段，不映射到数据库）
     */
    private transient String goodsImage;
}

