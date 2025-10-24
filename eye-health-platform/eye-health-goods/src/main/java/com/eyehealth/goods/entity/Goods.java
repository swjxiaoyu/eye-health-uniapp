package com.eyehealth.goods.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("goods_info")
public class Goods extends BaseEntity {
    
    /**
     * 商品名称
     */
    private String name;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 商品价格
     */
    private BigDecimal price;
    
    /**
     * 原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 库存数量
     */
    private Integer stock;
    
    /**
     * 销量
     */
    private Integer sales;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 商品图片JSON
     */
    private String images;
    
    /**
     * 规格参数JSON
     */
    private String specifications;
    
    /**
     * 使用方法
     */
    private String usageMethod;
    
    /**
     * 注意事项
     */
    private String precautions;
    
    /**
     * 溯源编码
     */
    private String traceCode;
    
    /**
     * 状态 0-下架 1-上架
     */
    private Integer status;
}

