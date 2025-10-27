package com.eyehealth.user.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 钱包登录DTO
 */
@Data
public class WalletLoginDTO {
    
    /**
     * 钱包地址 (0x开头的以太坊地址)
     */
    @NotBlank(message = "钱包地址不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "钱包地址格式不正确")
    private String walletAddress;
    
    /**
     * 登录类型 1-MetaMask 2-WalletConnect
     */
    private Integer loginType;
    
    /**
     * 昵称（首次登录时可选）
     */
    private String nickname;
}

