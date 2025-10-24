package com.eyehealth.goods.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 商品查询DTO
 */
@Data
public class GoodsQueryDTO {
    
    /**
     * 商品名称
     */
    private String name;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 最小价格
     */
    private BigDecimal minPrice;
    
    /**
     * 最大价格
     */
    private BigDecimal maxPrice;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 排序字段
     */
    private String orderBy;
    
    /**
     * 排序方向
     */
    private String orderDirection;
}
