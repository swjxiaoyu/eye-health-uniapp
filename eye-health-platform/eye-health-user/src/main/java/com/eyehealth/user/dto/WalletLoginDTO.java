package com.eyehealth.user.dto;

import lombok.Data;

/**
 * 钱包登录DTO
 */
@Data
public class WalletLoginDTO {
    
    /**
     * 钱包地址
     */
    private String walletAddress;
    
    /**
     * 登录类型 1-MetaMask 2-WalletConnect
     */
    private Integer loginType;
    
    /**
     * 昵称
     */
    private String nickname;
}








