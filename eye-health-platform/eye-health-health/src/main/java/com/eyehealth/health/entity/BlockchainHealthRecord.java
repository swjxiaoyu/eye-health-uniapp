package com.eyehealth.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 区块链健康记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("blockchain_health_record")
public class BlockchainHealthRecord extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 钱包地址
     */
    private String walletAddress;
    
    /**
     * 验光单数据
     */
    private String eyeExamData;
    
    /**
     * 日常用眼习惯
     */
    private String dailyHabits;
    
    /**
     * 用药记录
     */
    private String medicationRecord;
    
    /**
     * 交易哈希
     */
    private String transactionHash;
    
    /**
     * 区块号
     */
    private Long blockNumber;
    
    /**
     * 区块哈希
     */
    private String blockHash;
    
    /**
     * 网络类型
     */
    private String network;
    
    /**
     * 时间戳
     */
    private Long timestamp;
}

