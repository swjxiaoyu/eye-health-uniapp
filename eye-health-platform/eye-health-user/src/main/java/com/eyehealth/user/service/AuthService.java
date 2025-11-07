package com.eyehealth.user.service;

import cn.hutool.core.util.IdUtil;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.common.exception.BusinessException;
import com.eyehealth.common.util.JwtUtil;
import com.eyehealth.common.util.Web3Util;
import com.eyehealth.user.dto.WalletChallengeResponse;
import com.eyehealth.user.dto.WalletLoginResponse;
import com.eyehealth.user.entity.User;
import com.eyehealth.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务类
 * 处理钱包登录的挑战-签名机制
 */
@Service
public class AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private Web3Util web3Util;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    // Redis key前缀
    private static final String CHALLENGE_PREFIX = "wallet:challenge:";
    private static final long CHALLENGE_EXPIRE_MINUTES = 5; // 挑战消息5分钟过期
    
    /**
     * 获取钱包登录挑战
     *
     * @param walletAddress 钱包地址
     * @return 挑战响应
     */
    public WalletChallengeResponse getWalletChallenge(String walletAddress) {
        // 生成挑战消息
        long timestamp = System.currentTimeMillis();
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String challenge = String.format("Sign this message to login: %d", timestamp);
        
        // 存储挑战消息到Redis（5分钟过期）
        String challengeKey = CHALLENGE_PREFIX + walletAddress.toLowerCase();
        String challengeData = String.format("%s|%s|%d", challenge, nonce, timestamp);
        redisTemplate.opsForValue().set(challengeKey, challengeData, CHALLENGE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        return new WalletChallengeResponse(challenge, timestamp, nonce);
    }
    
    /**
     * 钱包登录（挑战-签名机制）
     *
     * @param walletAddress 钱包地址
     * @param signature 签名
     * @param message 挑战消息
     * @param timestamp 时间戳
     * @return 登录响应
     */
    @Transactional(rollbackFor = Exception.class)
    public WalletLoginResponse walletLogin(String walletAddress, String signature, String message, Long timestamp) {
        // 1. 验证挑战消息
        String challengeKey = CHALLENGE_PREFIX + walletAddress.toLowerCase();
        String storedChallengeData = redisTemplate.opsForValue().get(challengeKey);
        
        if (storedChallengeData == null) {
            throw new BusinessException("挑战消息已过期或不存在");
        }
        
        // 解析存储的挑战数据
        String[] parts = storedChallengeData.split("\\|");
        if (parts.length != 3) {
            throw new BusinessException("挑战消息格式错误");
        }
        
        String storedChallenge = parts[0];
        String storedNonce = parts[1];
        long storedTimestamp = Long.parseLong(parts[2]);
        
        // 验证挑战消息是否匹配
        if (!storedChallenge.equals(message)) {
            throw new BusinessException("挑战消息不匹配");
        }
        
        // 验证时间戳（5分钟内有效）
        long currentTime = System.currentTimeMillis();
        if (Math.abs(currentTime - storedTimestamp) > CHALLENGE_EXPIRE_MINUTES * 60 * 1000) {
            throw new BusinessException("挑战消息已过期");
        }
        
        // 2. 验证签名
        boolean isValid = web3Util.verifySignature(message, signature, walletAddress);
        if (!isValid) {
            throw new BusinessException("签名验证失败");
        }
        
        // 3. 清除已使用的挑战消息
        redisTemplate.delete(challengeKey);
        
        // 4. 查询或创建用户
        User user = userMapper.findByWalletAddress(walletAddress);
        if (user == null) {
            // 用户不存在，创建新用户
            user = createWalletUser(walletAddress);
        } else {
            // 用户已存在，更新最后登录时间
            user.setUpdatedTime(LocalDateTime.now());
            userMapper.updateById(user);
            
            // 检查用户状态
            if (!CommonConstant.USER_STATUS_NORMAL.equals(user.getStatus())) {
                throw new BusinessException("用户已被禁用");
            }
        }
        
        // 5. 生成JWT Token
        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername());
        Long expiresIn = 24 * 60 * 60L; // 24小时，单位：秒
        
        // 6. 构建响应
        WalletLoginResponse.UserInfo userInfo = new WalletLoginResponse.UserInfo(
            user.getUuid(),
            user.getWalletAddress(),
            user.getNickname(),
            user.getAvatar()
        );
        
        return new WalletLoginResponse(accessToken, null, expiresIn, userInfo);
    }
    
    /**
     * 创建钱包用户
     */
    private User createWalletUser(String walletAddress) {
        User user = new User();
        user.setUuid(IdUtil.simpleUUID());
        // 使用钱包地址作为用户名（前12位）
        user.setUsername("wallet_" + walletAddress.substring(2, 14));
        // 钱包登录不需要密码
        user.setPassword("");
        user.setWalletAddress(walletAddress);
        user.setLoginType(1); // 默认MetaMask类型
        user.setNickname("钱包用户");
        user.setStatus(CommonConstant.USER_STATUS_NORMAL);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.insert(user);
        return user;
    }
}

