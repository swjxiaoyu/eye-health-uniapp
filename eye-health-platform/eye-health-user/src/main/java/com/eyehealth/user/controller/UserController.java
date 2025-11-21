package com.eyehealth.user.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.user.dto.PasswordChangeDTO;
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
     *
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public ResultVO<UserVO> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        try {
            UserVO userVO = userService.register(registerDTO);
            return ResultVO.success("注册成功", userVO);
        } catch (Exception e) {
            return ResultVO.error("注册失败: " + e.getMessage());
        }
    }
    
    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果（包含token）
     */
    @PostMapping("/login")
    public ResultVO<String> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        try {
            String token = userService.login(loginDTO);
            return ResultVO.success("登录成功", token);
        } catch (Exception e) {
            return ResultVO.error("登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    public ResultVO<UserVO> getUserInfo() {
        try {
            Long userId = com.eyehealth.common.context.UserContext.getUserId();
            if (userId == null) {
                return ResultVO.error("未登录或登录已过期");
            }
            UserVO userVO = userService.getUserInfo(userId);
            return ResultVO.success("获取成功", userVO);
        } catch (Exception e) {
            return ResultVO.error("获取用户信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户信息
     *
     * @param userVO 用户信息
     * @return 更新结果
     */
    @PutMapping("/info")
    public ResultVO<UserVO> updateUserInfo(@Valid @RequestBody UserVO userVO) {
        try {
            Long userId = com.eyehealth.common.context.UserContext.getUserId();
            if (userId == null) {
                return ResultVO.error("未登录或登录已过期");
            }
            UserVO updatedUserVO = userService.updateUserInfo(userId, userVO);
            return ResultVO.success("更新成功", updatedUserVO);
        } catch (Exception e) {
            return ResultVO.error("更新用户信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改密码
     *
     * @param passwordDTO 密码信息
     * @return 修改结果
     */
    @PutMapping("/password")
    public ResultVO<Void> changePassword(@Valid @RequestBody PasswordChangeDTO passwordDTO) {
        try {
            // 验证确认密码
            if (!passwordDTO.getNewPassword().equals(passwordDTO.getConfirmPassword())) {
                return ResultVO.error("两次输入的新密码不一致");
            }
            
            Long userId = com.eyehealth.common.context.UserContext.getUserId();
            if (userId == null) {
                return ResultVO.error("未登录或登录已过期");
            }
            userService.changePassword(userId, passwordDTO.getOldPassword(), passwordDTO.getNewPassword());
            return ResultVO.success("密码修改成功", null);
        } catch (Exception e) {
            return ResultVO.error("密码修改失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户统计数据
     *
     * @return 统计数据
     */
    @GetMapping("/stats")
    public ResultVO<java.util.Map<String, Object>> getUserStats() {
        try {
            Long userId = com.eyehealth.common.context.UserContext.getUserId();
            if (userId == null) {
                return ResultVO.error("未登录或登录已过期");
            }
            java.util.Map<String, Object> stats = userService.getUserStats(userId);
            return ResultVO.success("获取成功", stats);
        } catch (Exception e) {
            return ResultVO.error("获取统计数据失败: " + e.getMessage());
        }
    }
}

