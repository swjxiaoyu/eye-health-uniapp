package com.eyehealth.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.common.exception.BusinessException;
import com.eyehealth.common.util.JwtUtil;
import com.eyehealth.user.dto.UserLoginDTO;
import com.eyehealth.user.dto.UserRegisterDTO;
import com.eyehealth.user.dto.WalletLoginDTO;
import com.eyehealth.user.entity.User;
import com.eyehealth.user.mapper.UserMapper;
import com.eyehealth.user.service.UserService;
import com.eyehealth.user.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(UserRegisterDTO registerDTO) {
        // 验证密码
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 检查用户名是否已存在
        if (findByUsername(registerDTO.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (StrUtil.isNotBlank(registerDTO.getEmail()) && findByEmail(registerDTO.getEmail()) != null) {
            throw new BusinessException("邮箱已被注册");
        }
        
        // 检查手机号是否已存在
        if (StrUtil.isNotBlank(registerDTO.getPhone()) && findByPhone(registerDTO.getPhone()) != null) {
            throw new BusinessException("手机号已被注册");
        }
        
        // 创建用户
        User user = new User();
        user.setUuid(IdUtil.simpleUUID());
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setNickname(StrUtil.isNotBlank(registerDTO.getNickname()) ? 
            registerDTO.getNickname() : registerDTO.getUsername());
        user.setStatus(CommonConstant.USER_STATUS_NORMAL);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.insert(user);
        
        return convertToVO(user);
    }
    
    @Override
    public String login(UserLoginDTO loginDTO) {
        // 查找用户
        User user = findByUsername(loginDTO.getUsername());
        if (user == null) {
            // 尝试通过邮箱查找
            if (StrUtil.contains(loginDTO.getUsername(), "@")) {
                user = findByEmail(loginDTO.getUsername());
            } else {
                // 尝试通过手机号查找
                user = findByPhone(loginDTO.getUsername());
            }
        }
        
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!CommonConstant.USER_STATUS_NORMAL.equals(user.getStatus())) {
            throw new BusinessException("用户已被禁用");
        }
        
        // 验证密码
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return token;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String walletLogin(WalletLoginDTO walletLoginDTO) {
        // 根据钱包地址查找用户
        User user = userMapper.findByWalletAddress(walletLoginDTO.getWalletAddress());
        
        // 如果用户不存在，自动创建新用户
        if (user == null) {
            user = new User();
            user.setUuid(IdUtil.simpleUUID());
            // 使用钱包地址作为用户名（前12位）
            user.setUsername("wallet_" + walletLoginDTO.getWalletAddress().substring(2, 14));
            // 钱包登录不需要密码
            user.setPassword("");
            user.setWalletAddress(walletLoginDTO.getWalletAddress());
            user.setLoginType(walletLoginDTO.getLoginType() != null ? walletLoginDTO.getLoginType() : 1);
            user.setNickname(StrUtil.isNotBlank(walletLoginDTO.getNickname()) ? 
                walletLoginDTO.getNickname() : "钱包用户");
            user.setStatus(CommonConstant.USER_STATUS_NORMAL);
            user.setCreatedTime(LocalDateTime.now());
            user.setUpdatedTime(LocalDateTime.now());
            
            userMapper.insert(user);
        } else {
            // 更新登录类型和时间
            user.setLoginType(walletLoginDTO.getLoginType() != null ? walletLoginDTO.getLoginType() : 1);
            user.setUpdatedTime(LocalDateTime.now());
            userMapper.updateById(user);
            
            // 检查用户状态
            if (!CommonConstant.USER_STATUS_NORMAL.equals(user.getStatus())) {
                throw new BusinessException("用户已被禁用");
            }
        }
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return token;
    }
    
    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    @Override
    public User findByEmail(String email) {
        return userMapper.findByEmail(email);
    }
    
    @Override
    public User findByPhone(String phone) {
        return userMapper.findByPhone(phone);
    }
    
    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUserInfo(Long userId, UserVO userVO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 检查手机号是否已被其他用户使用
        if (StrUtil.isNotBlank(userVO.getPhone()) && !userVO.getPhone().equals(user.getPhone())) {
            User existingUser = findByPhone(userVO.getPhone());
            if (existingUser != null && !existingUser.getId().equals(userId)) {
                throw new BusinessException("该手机号已被其他用户使用");
            }
        }
        
        // 检查邮箱是否已被其他用户使用
        if (StrUtil.isNotBlank(userVO.getEmail()) && !userVO.getEmail().equals(user.getEmail())) {
            User existingUser = findByEmail(userVO.getEmail());
            if (existingUser != null && !existingUser.getId().equals(userId)) {
                throw new BusinessException("该邮箱已被其他用户使用");
            }
        }
        
        // 更新用户信息
        user.setNickname(userVO.getNickname());
        user.setEmail(userVO.getEmail());
        user.setPhone(userVO.getPhone());
        user.setGender(userVO.getGender());
        user.setBirthday(userVO.getBirthday());
        user.setAvatar(userVO.getAvatar());
        // 背景图：与头像处理方式一致
        user.setBackgroundImage(userVO.getBackgroundImage());
        user.setUpdatedTime(LocalDateTime.now());
        
        // 打印更新信息用于调试
        System.out.println("更新用户信息 - ID: " + userId);
        System.out.println("头像: " + user.getAvatar());
        System.out.println("背景图: " + user.getBackgroundImage());
        
        userMapper.updateById(user);
        
        return convertToVO(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证旧密码
        if (StrUtil.isNotBlank(user.getPassword()) && !BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 验证新密码长度
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException("新密码长度必须在6-20位之间");
        }
        
        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword));
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.updateById(user);
    }
    
    @Override
    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 获取健康档案数量
            int healthRecords = getHealthRecordCount(userId);
            stats.put("healthRecords", healthRecords);
            
            // 获取订单数量
            int orders = getOrderCount(userId);
            stats.put("orders", orders);
            
            // 获取收藏商品数量
            int favorites = getFavoriteCount(userId);
            stats.put("favorites", favorites);
            
            // 获取优惠券数量
            int coupons = getCouponCount(userId);
            stats.put("coupons", coupons);
            
        } catch (Exception e) {
            // 如果获取失败，返回默认值
            stats.put("healthRecords", 0);
            stats.put("orders", 0);
            stats.put("favorites", 0);
            stats.put("coupons", 0);
        }
        
        return stats;
    }
    
    /**
     * 获取健康档案数量
     */
    private int getHealthRecordCount(Long userId) {
        try {
            return userMapper.getHealthRecordCount(userId);
        } catch (Exception e) {
            System.err.println("获取健康档案数量失败: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 获取订单数量
     */
    private int getOrderCount(Long userId) {
        try {
            return userMapper.getOrderCount(userId);
        } catch (Exception e) {
            System.err.println("获取订单数量失败: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 获取收藏商品数量
     */
    private int getFavoriteCount(Long userId) {
        try {
            return userMapper.getFavoriteCount(userId);
        } catch (Exception e) {
            System.err.println("获取收藏商品数量失败: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 获取优惠券数量
     */
    private int getCouponCount(Long userId) {
        try {
            return userMapper.getCouponCount(userId);
        } catch (Exception e) {
            System.err.println("获取优惠券数量失败: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * 转换为VO
     */
    private UserVO convertToVO(User user) {
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user, userVO);
        return userVO;
    }
}

