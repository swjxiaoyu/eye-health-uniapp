package com.eyehealth.goods.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品信息VO
 */
@Data
public class GoodsVO {
    
    /**
     * 商品ID
     */
    private Long id;
    
    /**
     * 商品名称
     */
    private String name;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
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
     * 商品图片列表
     */
    private List<String> images;
    
    /**
     * 主图（第一张图片）
     */
    private String image;
    
    /**
     * 规格参数
     */
    private Object specifications;
    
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
    
    /**
     * 创建时间
     */
    private String createdTime;
    
    /**
     * 区块链产品ID（用于区块链注册）
     */
    private String productId;
    
    /**
     * 制造商
     */
    private String manufacturer;
    
    /**
     * 批次号
     */
    private String batchNumber;
    
    /**
     * 生产日期（Unix时间戳）
     */
    private Long productionDate;
    
    /**
     * 过期日期（Unix时间戳）
     */
    private Long expiryDate;
    
    /**
     * 区块链交易哈希
     */
    private String blockchainTxHash;
    
    /**
     * 是否已注册到区块链 0-否 1-是
     */
    private Integer blockchainRegistered;
}

