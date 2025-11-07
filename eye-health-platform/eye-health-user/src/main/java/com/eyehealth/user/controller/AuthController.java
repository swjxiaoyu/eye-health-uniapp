package com.eyehealth.user.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.user.dto.WalletChallengeRequest;
import com.eyehealth.user.dto.WalletChallengeResponse;
import com.eyehealth.user.dto.WalletLoginRequest;
import com.eyehealth.user.dto.WalletLoginResponse;
import com.eyehealth.user.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 认证控制器
 * 处理钱包登录的挑战-签名机制
 */
@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 获取钱包登录挑战
     *
     * @param request 挑战请求
     * @return 挑战响应
     */
    @PostMapping("/wallet/challenge")
    public ResultVO<WalletChallengeResponse> getWalletChallenge(@Valid @RequestBody WalletChallengeRequest request) {
        try {
            WalletChallengeResponse response = authService.getWalletChallenge(request.getWalletAddress());
            return ResultVO.success("获取挑战成功", response);
        } catch (Exception e) {
            return ResultVO.error("获取挑战失败: " + e.getMessage());
        }
    }
    
    /**
     * 钱包登录（挑战-签名机制）
     *
     * @param request 登录请求
     * @return 登录响应
     */
    @PostMapping("/wallet/login")
    public ResultVO<WalletLoginResponse> walletLogin(@Valid @RequestBody WalletLoginRequest request) {
        try {
            WalletLoginResponse response = authService.walletLogin(
                request.getWalletAddress(),
                request.getSignature(),
                request.getMessage(),
                request.getTimestamp()
            );
            return ResultVO.success("登录成功", response);
        } catch (RuntimeException e) {
            return ResultVO.error(e.getMessage());
        } catch (Exception e) {
            return ResultVO.error("登录失败: " + e.getMessage());
        }
    }
}

