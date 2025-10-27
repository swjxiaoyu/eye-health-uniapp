package com.eyehealth.health.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 区块链数据授权VO
 */
@Data
public class BlockchainDataAuthorizationVO {
    
    /**
     * 授权ID
     */
    private Long id;
    
    /**
     * 数据所有者用户ID
     */
    private Long ownerId;
    
    /**
     * 所有者钱包地址
     */
    private String ownerWalletAddress;
    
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
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", shape = JsonFormat.Shape.STRING)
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
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}

