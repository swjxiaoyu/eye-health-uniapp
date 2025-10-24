package com.eyehealth.user.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.user.dto.UserLoginDTO;
import com.eyehealth.user.dto.UserRegisterDTO;
import com.eyehealth.user.service.UserService;
import com.eyehealth.user.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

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
     * 获取用户信息
     */
    @GetMapping("/info")
    public ResultVO<UserVO> getUserInfo(@RequestHeader(value = "userId", required = false) Long userId) {
        // 暂时使用测试用户ID，后续可以添加token解析逻辑
        if (userId == null) {
            userId = 1L; // 使用测试用户ID
        }
        UserVO userVO = userService.getUserInfo(userId);
        return ResultVO.success(userVO);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public ResultVO<UserVO> updateUserInfo(@RequestHeader("userId") Long userId,
                                          @Valid @RequestBody UserVO userVO) {
        UserVO result = userService.updateUserInfo(userId, userVO);
        return ResultVO.success("更新成功", result);
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/password")
    public ResultVO<Void> changePassword(@RequestHeader("userId") Long userId,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        userService.changePassword(userId, oldPassword, newPassword);
        return ResultVO.success("密码修改成功");
    }
}
