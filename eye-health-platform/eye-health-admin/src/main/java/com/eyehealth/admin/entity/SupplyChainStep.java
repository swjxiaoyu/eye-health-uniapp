package com.eyehealth.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 供应链环节实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supply_chain_step")
public class SupplyChainStep extends BaseEntity {
    
    /**
     * 产品ID（区块链产品ID）
     */
    private String productId;
    
    /**
     * 关联的商品ID（关联goods_info表）
     */
    private Long goodsId;
    
    /**
     * 环节名称（如：原料采购、生产制造、质量检测、包装入库、发货配送）
     */
    private String stepName;
    
    /**
     * 位置
     */
    private String location;
    
    /**
     * 操作员
     */
    private String operator;
    
    /**
     * 备注信息
     */
    private String notes;
    
    /**
     * 区块链交易哈希（如果已注册到区块链）
     */
    private String blockchainTxHash;
    
    /**
     * 是否已注册到区块链 0-否 1-是
     */
    private Integer blockchainRegistered;
    
    /**
     * 环节顺序（用于排序）
     */
    private Integer stepOrder;
}

