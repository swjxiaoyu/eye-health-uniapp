# Eye Health Platform - 用户模块

## 模块说明
用户模块负责用户相关的所有功能，包括：
- 用户注册和登录
- 个人信息管理
- 用户资料维护
- 用户状态管理

## 功能特性
- 用户注册/登录
- 个人信息编辑
- 头像上传
- 密码修改
- 用户状态管理
- 用户权限控制

## 目录结构
```
src/main/java/com/eyehealth/user/
├── controller/      # 控制器
├── service/         # 服务层
├── mapper/          # 数据访问层
├── entity/          # 用户实体
├── dto/             # 用户DTO
└── vo/              # 用户VO
```

## API接口
- POST /api/user/register - 用户注册
- POST /api/user/login - 用户登录
- GET /api/user/profile - 获取用户信息
- PUT /api/user/profile - 更新用户信息
- PUT /api/user/password - 修改密码
- POST /api/user/avatar - 上传头像
