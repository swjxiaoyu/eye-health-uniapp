package com.eyehealth.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 获取钱包登录挑战请求
 */
@Data
public class WalletChallengeRequest {
    /**
     * 钱包地址（必须以0x开头，42个字符）
     */
    @NotBlank(message = "钱包地址不能为空")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "钱包地址格式不正确")
    private String walletAddress;
}

