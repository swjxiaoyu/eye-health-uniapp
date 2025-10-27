package com.eyehealth.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 区块链数据授权实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("blockchain_data_authorization")
public class BlockchainDataAuthorization extends BaseEntity {
    
    /**
     * 数据所有者用户ID
     */
    private Long ownerId;
    
    /**
     * 被授权地址
     */
    private String authorizedAddress;
    
    /**
     * 授权类型
     */
    private String authorizationType;
    
    /**
     * 授权时长（秒）
     */
    private Integer duration;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 状态 0-已撤销 1-有效
     */
    private Integer status;
    
    /**
     * 交易哈希
     */
    private String transactionHash;
    
    /**
     * 区块号
     */
    private Long blockNumber;
}

