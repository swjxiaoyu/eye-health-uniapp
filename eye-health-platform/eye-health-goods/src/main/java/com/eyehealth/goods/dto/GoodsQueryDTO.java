package com.eyehealth.goods.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品查询DTO
 */
@Data
public class GoodsQueryDTO {

    /**
     * 商品名称（模糊查询）
     */
    private String name;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 最低价格
     */
    private BigDecimal minPrice;

    /**
     * 最高价格
     */
    private BigDecimal maxPrice;

    /**
     * 状态 0-下架 1-上架
     */
    private Integer status;
}







