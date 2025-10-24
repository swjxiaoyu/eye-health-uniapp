package com.eyehealth.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.common.exception.BusinessException;
import com.eyehealth.user.dto.UserLoginDTO;
import com.eyehealth.user.dto.UserRegisterDTO;
import com.eyehealth.user.entity.User;
import com.eyehealth.user.mapper.UserMapper;
import com.eyehealth.user.service.UserService;
import com.eyehealth.user.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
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
        
        save(user);
        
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
        
        // TODO: 生成JWT Token
        return "jwt_token_placeholder";
    }
    
    @Override
    public User findByUsername(String username) {
        return baseMapper.findByUsername(username);
    }
    
    @Override
    public User findByEmail(String email) {
        return baseMapper.findByEmail(email);
    }
    
    @Override
    public User findByPhone(String phone) {
        return baseMapper.findByPhone(phone);
    }
    
    @Override
    public UserVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUserInfo(Long userId, UserVO userVO) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 更新用户信息
        user.setNickname(userVO.getNickname());
        user.setEmail(userVO.getEmail());
        user.setPhone(userVO.getPhone());
        user.setGender(userVO.getGender());
        user.setBirthday(userVO.getBirthday());
        user.setAvatar(userVO.getAvatar());
        user.setUpdatedTime(LocalDateTime.now());
        
        updateById(user);
        
        return convertToVO(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword));
        user.setUpdatedTime(LocalDateTime.now());
        
        updateById(user);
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

