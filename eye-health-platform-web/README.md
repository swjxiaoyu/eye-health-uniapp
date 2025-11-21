# 眼健康平台 - PC端用户前端

## 项目简介

基于Vue3 + Vite + Element Plus开发的PC端用户前端，对应移动端（uniApp）的功能。

## 技术栈

- **Vue 3** - 组合式API
- **Vite** - 构建工具
- **Element Plus** - UI组件库
- **Vue Router** - 路由管理
- **Pinia** - 状态管理
- **Axios** - HTTP请求

## 开发

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产构建
npm run preview
```

## 项目结构

```
src/
├── apis/          # API接口封装
├── layouts/        # 布局组件
├── router/         # 路由配置
├── stores/         # Pinia状态管理
├── styles/         # 全局样式
└── views/          # 页面组件
    ├── auth/       # 登录注册
    ├── home/       # 首页
    ├── mall/       # 商城
    ├── product/    # 产品相关
    ├── cart/       # 购物车
    ├── order/      # 订单相关
    ├── payment/    # 支付相关
    ├── health/     # 健康档案
    ├── ai/         # AI功能
    ├── profile/    # 个人中心
    ├── address/    # 地址管理
    ├── favorite/   # 收藏
    ├── coupon/     # 优惠券
    └── service/    # 客服中心
```

## 端口

- 开发服务器: http://localhost:5174
- API后端: http://localhost:8080/api




















