package com.eyehealth.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 钱包登录请求（挑战-签名机制）
 */
@Data
public class WalletLoginRequest {
    /**
     * 钱包地址
     */
    @NotBlank(message = "钱包地址不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "钱包地址格式不正确")
    private String walletAddress;

    /**
     * 签名
     */
    @NotBlank(message = "签名不能为空")
    private String signature;

    /**
     * 挑战消息
     */
    @NotBlank(message = "挑战消息不能为空")
    private String message;

    /**
     * 时间戳
     */
    private Long timestamp;
}

