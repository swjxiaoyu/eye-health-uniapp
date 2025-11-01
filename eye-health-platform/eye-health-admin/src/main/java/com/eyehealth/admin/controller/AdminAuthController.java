package com.eyehealth.admin.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.eyehealth.admin.entity.AdminUser;
import com.eyehealth.admin.mapper.AdminUserMapper;
import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.util.JwtUtil;
import com.eyehealth.common.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员认证控制器
 */
@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {
    
    @Autowired
    private AdminUserMapper adminUserMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public ResultVO<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        
        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            return ResultVO.error("用户名或密码不能为空");
        }
        
        // 查询管理员
        AdminUser admin = adminUserMapper.selectByUsername(username);
        if (admin == null) {
            return ResultVO.error("用户名或密码错误");
        }
        
        // 检查状态
        if (admin.getStatus() == null || admin.getStatus() == 0) {
            return ResultVO.error("账户已被禁用");
        }
        
        // 验证密码（使用Hutool BCrypt）
        if (!BCrypt.checkpw(password, admin.getPassword())) {
            return ResultVO.error("用户名或密码错误");
        }
        
        // 生成JWT token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());
        
        // 返回数据（不返回密码）
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar());
        userInfo.put("email", admin.getEmail());
        userInfo.put("phone", admin.getPhone());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", userInfo);
        
        return ResultVO.success("登录成功", data);
    }
    
    /**
     * 获取当前登录管理员信息
     */
    @GetMapping("/info")
    public ResultVO<Map<String, Object>> getCurrentUser() {
        // 从UserContext获取用户ID（通过JwtInterceptor设置）
        Long userId = UserContext.getUserId();
        
        if (userId == null) {
            return ResultVO.error("未登录");
        }
        
        AdminUser admin = adminUserMapper.selectById(userId);
        if (admin == null) {
            return ResultVO.error("管理员不存在");
        }
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar());
        userInfo.put("email", admin.getEmail());
        userInfo.put("phone", admin.getPhone());
        userInfo.put("status", admin.getStatus());
        
        return ResultVO.success(userInfo);
    }
    
    /**
     * 管理员注册
     */
    @PostMapping("/register")
    public ResultVO<Map<String, Object>> register(@RequestBody Map<String, String> registerData) {
        String username = registerData.get("username");
        String password = registerData.get("password");
        String nickname = registerData.get("nickname");
        String email = registerData.get("email");
        String phone = registerData.get("phone");
        
        // 验证必填字段
        if (username == null || username.trim().isEmpty()) {
            return ResultVO.error("用户名不能为空");
        }
        
        if (password == null || password.trim().isEmpty()) {
            return ResultVO.error("密码不能为空");
        }
        
        // 验证密码长度（至少6位）
        if (password.length() < 6) {
            return ResultVO.error("密码长度至少6位");
        }
        
        // 验证用户名长度（3-20位）
        if (username.length() < 3 || username.length() > 20) {
            return ResultVO.error("用户名长度为3-20位");
        }
        
        // 验证用户名格式（只允许字母、数字、下划线）
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            return ResultVO.error("用户名只能包含字母、数字和下划线");
        }
        
        // 检查用户名是否已存在
        AdminUser existingAdmin = adminUserMapper.selectByUsername(username);
        if (existingAdmin != null) {
            return ResultVO.error("用户名已存在");
        }
        
        // 检查邮箱是否已存在（如果提供了邮箱）
        if (email != null && !email.trim().isEmpty()) {
            // 这里可以添加邮箱格式验证和唯一性检查
            // 暂时省略邮箱唯一性检查，因为表结构可能没有邮箱唯一索引
        }
        
        // 创建管理员账户
        AdminUser admin = new AdminUser();
        admin.setUsername(username.trim());
        // 密码加密（使用Hutool BCrypt）
        admin.setPassword(BCrypt.hashpw(password));
        admin.setNickname(nickname != null ? nickname.trim() : username.trim());
        admin.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : null);
        admin.setPhone(phone != null && !phone.trim().isEmpty() ? phone.trim() : null);
        admin.setStatus(1); // 默认启用
        
        // 插入数据库
        int result = adminUserMapper.insert(admin);
        if (result <= 0) {
            return ResultVO.error("注册失败，请稍后重试");
        }
        
        // 注册成功后自动登录，生成token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());
        
        // 返回数据（不返回密码）
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar());
        userInfo.put("email", admin.getEmail());
        userInfo.put("phone", admin.getPhone());
        userInfo.put("status", admin.getStatus());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", userInfo);
        
        return ResultVO.success("注册成功", data);
    }
    
    /**
     * 更新当前管理员信息
     */
    @PutMapping("/info")
    public ResultVO<Map<String, Object>> updateCurrentUser(@RequestBody Map<String, String> updateData) {
        // 从UserContext获取用户ID
        Long userId = UserContext.getUserId();
        
        if (userId == null) {
            return ResultVO.error("未登录");
        }
        
        AdminUser admin = adminUserMapper.selectById(userId);
        if (admin == null) {
            return ResultVO.error("管理员不存在");
        }
        
        // 更新可修改的字段（不允许修改用户名和密码）
        if (updateData.containsKey("nickname")) {
            admin.setNickname(updateData.get("nickname"));
        }
        if (updateData.containsKey("email")) {
            String email = updateData.get("email");
            admin.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : null);
        }
        if (updateData.containsKey("phone")) {
            String phone = updateData.get("phone");
            admin.setPhone(phone != null && !phone.trim().isEmpty() ? phone.trim() : null);
        }
        if (updateData.containsKey("avatar")) {
            admin.setAvatar(updateData.get("avatar"));
        }
        
        // 更新数据库
        int result = adminUserMapper.updateById(admin);
        if (result <= 0) {
            return ResultVO.error("更新失败，请稍后重试");
        }
        
        // 返回更新后的信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar());
        userInfo.put("email", admin.getEmail());
        userInfo.put("phone", admin.getPhone());
        userInfo.put("status", admin.getStatus());
        
        return ResultVO.success("更新成功", userInfo);
    }
    
    /**
     * 钱包登录
     */
    @PostMapping("/wallet-login")
    public ResultVO<Map<String, Object>> walletLogin(@RequestBody Map<String, Object> walletLoginData) {
        String walletAddress = (String) walletLoginData.get("walletAddress");
        Integer loginType = walletLoginData.get("loginType") != null ? 
            (walletLoginData.get("loginType") instanceof Integer ? 
                (Integer) walletLoginData.get("loginType") : 
                Integer.valueOf(walletLoginData.get("loginType").toString())) : 
            null;
        String nickname = (String) walletLoginData.get("nickname");
        
        // 验证钱包地址
        if (walletAddress == null || walletAddress.trim().isEmpty()) {
            return ResultVO.error("钱包地址不能为空");
        }
        
        // 验证钱包地址格式（0x开头的42位十六进制字符串）
        if (!walletAddress.matches("^0x[a-fA-F0-9]{40}$")) {
            return ResultVO.error("钱包地址格式不正确");
        }
        
        // 验证登录类型（1-MetaMask, 2-WalletConnect）
        if (loginType == null || (loginType != 1 && loginType != 2)) {
            return ResultVO.error("登录类型不正确（1-MetaMask, 2-WalletConnect）");
        }
        
        // 转换为小写（钱包地址统一使用小写）
        walletAddress = walletAddress.toLowerCase();
        
        // 查询管理员是否存在
        AdminUser admin = adminUserMapper.selectByWalletAddress(walletAddress);
        
        // 如果管理员不存在，自动创建
        if (admin == null) {
            admin = new AdminUser();
            // 生成唯一用户名（使用钱包地址的后10位）
            String username = "admin_wallet_" + walletAddress.substring(walletAddress.length() - 10);
            
            // 检查用户名是否已存在（理论上不会，但防止冲突）
            AdminUser existingAdmin = adminUserMapper.selectByUsername(username);
            if (existingAdmin != null) {
                // 如果用户名已存在，使用钱包地址的哈希值
                username = "admin_wallet_" + walletAddress.substring(walletAddress.length() - 8);
            }
            
            admin.setUsername(username);
            admin.setPassword(""); // 钱包登录用户不使用密码
            admin.setNickname(nickname != null && !nickname.trim().isEmpty() ? 
                nickname.trim() : "钱包管理员");
            admin.setWalletAddress(walletAddress);
            admin.setLoginType(loginType);
            admin.setStatus(1); // 默认启用
            
            // 插入数据库
            int result = adminUserMapper.insert(admin);
            if (result <= 0) {
                return ResultVO.error("创建管理员账户失败，请稍后重试");
            }
        } else {
            // 如果管理员已存在，检查状态
            if (admin.getStatus() == null || admin.getStatus() == 0) {
                return ResultVO.error("账户已被禁用");
            }
            
            // 更新登录类型和最后登录时间
            admin.setLoginType(loginType);
            adminUserMapper.updateById(admin);
        }
        
        // 生成JWT token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());
        
        // 返回数据（不返回密码）
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("avatar", admin.getAvatar());
        userInfo.put("email", admin.getEmail());
        userInfo.put("phone", admin.getPhone());
        userInfo.put("walletAddress", admin.getWalletAddress());
        userInfo.put("loginType", admin.getLoginType());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", userInfo);
        
        return ResultVO.success("登录成功", data);
    }
    
    /**
     * 退出登录（前端删除token即可）
     */
    @PostMapping("/logout")
    public ResultVO<Void> logout() {
        return ResultVO.success("退出成功");
    }
}

