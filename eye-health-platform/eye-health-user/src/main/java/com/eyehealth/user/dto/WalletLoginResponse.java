package com.eyehealth.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 钱包登录响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletLoginResponse {
    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌（可选）
     */
    private String refreshToken;

    /**
     * 过期时间（秒）
     */
    private Long expiresIn;

    /**
     * 用户信息
     */
    private UserInfo user;

    /**
     * 用户信息内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private String userId;
        private String walletAddress;
        private String nickname;
        private String avatar;
    }
}

