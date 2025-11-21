package com.eyehealth.user.service;

import com.eyehealth.user.dto.UserLoginDTO;
import com.eyehealth.user.dto.UserRegisterDTO;
import com.eyehealth.user.dto.WalletLoginDTO;
import com.eyehealth.user.entity.User;
import com.eyehealth.user.vo.UserVO;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户注册
     */
    UserVO register(UserRegisterDTO registerDTO);
    
    /**
     * 用户登录
     */
    String login(UserLoginDTO loginDTO);
    
    /**
     * 钱包登录
     */
    String walletLogin(WalletLoginDTO walletLoginDTO);
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     */
    User findByEmail(String email);
    
    /**
     * 根据手机号查找用户
     */
    User findByPhone(String phone);
    
    /**
     * 获取用户信息
     */
    UserVO getUserInfo(Long userId);
    
    /**
     * 更新用户信息
     */
    UserVO updateUserInfo(Long userId, UserVO userVO);
    
    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 获取用户统计数据
     */
    Map<String, Object> getUserStats(Long userId);
}








