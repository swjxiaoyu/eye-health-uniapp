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

