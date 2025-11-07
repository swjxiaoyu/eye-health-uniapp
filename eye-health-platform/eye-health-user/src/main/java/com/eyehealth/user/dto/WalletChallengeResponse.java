package com.eyehealth.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取钱包登录挑战响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletChallengeResponse {
    /**
     * 挑战消息
     */
    private String challenge;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 随机nonce
     */
    private String nonce;
}

