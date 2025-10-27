package com.eyehealth.user.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.user.dto.UserLoginDTO;
import com.eyehealth.user.dto.UserRegisterDTO;
import com.eyehealth.user.dto.WalletLoginDTO;
import com.eyehealth.user.service.UserService;
import com.eyehealth.user.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResultVO<UserVO> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        UserVO userVO = userService.register(registerDTO);
        return ResultVO.success("注册成功", userVO);
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResultVO<String> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        String token = userService.login(loginDTO);
        return ResultVO.success("登录成功", token);
    }
    
    /**
     * 钱包登录
     */
    @PostMapping("/wallet-login")
    public ResultVO<String> walletLogin(@Valid @RequestBody WalletLoginDTO walletLoginDTO) {
        String token = userService.walletLogin(walletLoginDTO);
        return ResultVO.success("登录成功", token);
    }
    
    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public ResultVO<UserVO> getUserInfo() {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        UserVO userVO = userService.getUserInfo(userId);
        return ResultVO.success(userVO);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public ResultVO<UserVO> updateUserInfo(@Valid @RequestBody UserVO userVO) {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        UserVO result = userService.updateUserInfo(userId, userVO);
        return ResultVO.success("更新成功", result);
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/password")
    public ResultVO<Void> changePassword(@RequestBody Map<String, String> passwordData) {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            return ResultVO.error("原密码和新密码不能为空");
        }
        
        userService.changePassword(userId, oldPassword, newPassword);
        return ResultVO.success("密码修改成功");
    }
    
    /**
     * 获取用户统计数据
     */
    @GetMapping("/stats")
    public ResultVO<Map<String, Object>> getUserStats() {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        Map<String, Object> stats = userService.getUserStats(userId);
        return ResultVO.success(stats);
    }
}
