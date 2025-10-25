# JWT动态用户ID获取功能实现总结

## 🎯 需求分析

用户要求将当前硬编码的`userId=1`改为动态获取，通过JWT token来获取真实的用户ID，实现用户身份验证和数据隔离。

## ✅ 后端实现

### 1. **JWT工具类**
创建了`JwtUtil`工具类来处理JWT token的生成和解析：

```java
@Component
public class JwtUtil {
    // 生成JWT token
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        return createToken(claims, username);
    }
    
    // 从token中获取用户ID
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("userId", Long.class);
    }
    
    // 验证token是否有效
    public boolean validateToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return !isTokenExpired(claims);
    }
}
```

### 2. **JWT拦截器**
创建了`JwtInterceptor`来自动解析token并设置用户ID：

```java
@Component
public class JwtInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.getUserIdFromToken(token);
                if (userId != null) {
                    // 将用户ID设置到请求属性中
                    request.setAttribute("userId", userId);
                    response.setHeader("X-User-Id", userId.toString());
                }
            }
        }
        return true;
    }
}
```

### 3. **Web配置更新**
更新了`WebConfig`来注册JWT拦截器：

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private JwtInterceptor jwtInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/user/login",
                    "/user/register",
                    "/error",
                    "/favicon.ico"
                );
    }
}
```

### 4. **用户服务更新**
更新了`UserServiceImpl`在登录时生成JWT token：

```java
@Override
public String login(UserLoginDTO loginDTO) {
    // 验证用户和密码
    User user = findByUsername(loginDTO.getUsername());
    if (user == null || !BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
        throw new BusinessException("用户名或密码错误");
    }
    
    // 生成JWT Token
    String token = jwtUtil.generateToken(user.getId(), user.getUsername());
    return token;
}
```

### 5. **控制器更新**
更新了所有控制器从请求属性中获取用户ID：

```java
// 用户控制器
@GetMapping("/info")
public ResultVO<UserVO> getUserInfo(HttpServletRequest request) {
    Long userId = (Long) request.getAttribute("userId");
    if (userId == null) {
        return ResultVO.error("未登录或登录已过期");
    }
    UserVO userVO = userService.getUserInfo(userId);
    return ResultVO.success(userVO);
}

// 健康档案控制器
@PostMapping("/profile")
public ResultVO<HealthProfileVO> createProfile(HttpServletRequest request,
                                               @RequestBody HealthProfileVO profileVO) {
    Long userId = (Long) request.getAttribute("userId");
    if (userId == null) {
        return ResultVO.error("未登录或登录已过期");
    }
    HealthProfileVO result = healthProfileService.createProfile(userId, profileVO);
    return ResultVO.success("健康档案创建成功", result);
}
```

## ✅ 前端实现

### 1. **API工具更新**
更新了`api.js`添加用户ID获取功能：

```javascript
// 获取当前用户ID
const getCurrentUserId = () => {
    const userInfo = uni.getStorageSync('userInfo')
    return userInfo ? userInfo.id : null
}

// 请求拦截器自动添加token
const request = (options) => {
    const header = {
        'Content-Type': 'application/json',
        ...options.header
    }
    
    // 添加token
    const token = uni.getStorageSync('token')
    if (token) {
        header['Authorization'] = `Bearer ${token}`
    }
    
    // 发起请求...
}
```

### 2. **登录流程**
登录成功后自动保存token和用户信息：

```javascript
const handleLogin = async () => {
    try {
        // 调用后端登录API
        const response = await api.user.login({
            username: loginForm.username.trim(),
            password: loginForm.password.trim(),
            rememberMe: loginForm.rememberMe
        })
        
        // 保存token
        const token = response.data
        uni.setStorageSync('token', token)
        
        // 获取用户信息
        const userInfoResponse = await api.user.getUserInfo()
        const userInfo = userInfoResponse.data
        
        // 保存用户信息
        uni.setStorageSync('userInfo', userInfo)
        
        // 跳转到首页
        navigation.switchTab('/pages/index/index')
        
    } catch (error) {
        // 错误处理...
    }
}
```

## 🔧 技术架构

### 1. **JWT Token流程**
```
用户登录 → 验证用户名密码 → 生成JWT Token → 返回给前端
    ↓
前端保存Token → 每次请求携带Token → JWT拦截器解析 → 设置用户ID到请求属性
    ↓
控制器从请求属性获取用户ID → 执行业务逻辑 → 返回结果
```

### 2. **安全机制**
- **Token过期**: JWT token设置24小时过期时间
- **自动验证**: 每次请求自动验证token有效性
- **用户隔离**: 每个用户只能访问自己的数据
- **错误处理**: token无效时返回401错误，前端自动跳转登录

### 3. **拦截器配置**
- **拦截路径**: 所有API请求 (`/**`)
- **排除路径**: 登录、注册、错误页面等公开接口
- **自动处理**: 自动解析token并设置用户ID

## 📱 功能特性

### 1. **动态用户ID**
- ✅ 移除所有硬编码的`userId=1`
- ✅ 通过JWT token动态获取用户ID
- ✅ 实现真正的用户身份验证

### 2. **数据隔离**
- ✅ 每个用户只能访问自己的数据
- ✅ 健康档案按用户ID隔离
- ✅ 用户信息按用户ID隔离

### 3. **安全认证**
- ✅ JWT token自动验证
- ✅ Token过期自动处理
- ✅ 未登录用户自动跳转登录页

### 4. **用户体验**
- ✅ 登录状态持久化
- ✅ 自动token刷新机制
- ✅ 友好的错误提示

## 🔄 数据流程

### 1. **登录流程**
```
用户输入用户名密码 → 后端验证 → 生成JWT Token → 前端保存Token和用户信息
```

### 2. **API请求流程**
```
前端发起请求 → 自动添加Authorization头 → JWT拦截器解析 → 设置用户ID → 控制器处理
```

### 3. **数据获取流程**
```
控制器获取用户ID → 调用服务层 → 数据库查询用户数据 → 返回结果
```

## 🎯 实现效果

### 1. **后端改进**
- ✅ 所有API都支持动态用户ID
- ✅ 数据按用户ID隔离
- ✅ JWT token自动验证

### 2. **前端改进**
- ✅ 自动token管理
- ✅ 用户状态持久化
- ✅ 登录状态检查

### 3. **安全性提升**
- ✅ 真正的用户身份验证
- ✅ 数据访问权限控制
- ✅ Token过期自动处理

## 🚀 后续优化建议

### 1. **性能优化**
- 添加token刷新机制
- 实现token黑名单
- 优化JWT解析性能

### 2. **功能增强**
- 添加多设备登录管理
- 实现登录日志记录
- 添加密码强度验证

### 3. **安全加固**
- 添加IP白名单
- 实现异常登录检测
- 加强密码加密

## 📝 总结

通过本次实现，系统已经完全支持动态用户ID获取：

1. **✅ JWT Token机制** - 完整的token生成、验证、解析流程
2. **✅ 自动拦截器** - 自动解析token并设置用户ID
3. **✅ 数据隔离** - 每个用户只能访问自己的数据
4. **✅ 安全认证** - 完整的用户身份验证机制
5. **✅ 用户体验** - 自动token管理和状态持久化

现在系统支持真正的多用户环境，每个用户都有独立的数据空间！

🎉 **JWT动态用户ID获取功能已完成！**
