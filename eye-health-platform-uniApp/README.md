# 全球去中心化眼健康平台 - uniApp版本

## 项目简介

这是一个基于uniApp开发的全球去中心化眼健康平台移动端应用，使用Vue3组合式API开发，提供完整的眼健康管理、产品购买、AI推荐等功能。

## 技术栈

- **框架**: uniApp
- **前端**: Vue3 + Composition API
- **样式**: CSS3 + Flexbox
- **平台**: 支持微信小程序、H5、App等多端

## 功能特性

### 🏠 首页
- 平台概览和快捷功能入口
- 推荐产品展示
- 健康档案快速预览
- 搜索功能

### 🛒 商城
- 产品分类浏览
- 搜索和筛选功能
- 产品详情展示
- 购物车管理

### 📋 健康档案
- 健康数据管理
- 分类筛选
- 统计信息展示
- 快速添加功能

### 🤖 AI智能推荐
- 基于健康档案的个性化推荐
- 症状分析功能
- 推荐历史记录
- 个性化设置

### 💬 多模态对话
- 文字/语音/图片输入
- 智能AI回复
- 快捷回复标签
- 实时对话体验

### 👤 个人中心
- 用户信息管理
- 统计数据展示
- 功能菜单导航
- 设置和退出登录

## 页面结构

```
pages/
├── index/                 # 首页
├── mall/                  # 商城
├── product-detail/        # 产品详情
├── cart/                  # 购物车
├── order-confirm/         # 订单确认
├── payment/               # 支付页面
├── payment-success/       # 支付成功
├── health-record/         # 健康档案
├── ai-recommend/         # AI智能推荐
├── product-trace/        # 产品溯源
├── multimodal-chat/      # 多模态对话
├── profile/              # 个人中心
├── login/                # 登录
├── register/             # 注册
├── my-orders/            # 我的订单
├── order-detail/         # 订单详情
├── address-manage/       # 收货地址管理
├── my-favorites/         # 我的收藏
├── coupons/              # 优惠券
└── customer-service/     # 客服中心
```

## 开发规范

### Vue3 组合式API使用
- 使用 `<script setup>` 语法
- 响应式数据使用 `ref` 和 `reactive`
- 计算属性使用 `computed`
- 生命周期使用 `onMounted` 等

### 样式规范
- 使用rpx单位适配不同屏幕
- 统一的颜色方案（主色调：#27ae60）
- 卡片式布局设计
- 响应式设计

### 代码结构
```vue
<template>
  <!-- 模板内容 -->
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'

// 响应式数据
const data = ref('')

// 计算属性
const computedValue = computed(() => {
  return data.value
})

// 方法
const handleClick = () => {
  // 处理逻辑
}

// 生命周期
onMounted(() => {
  // 初始化逻辑
})
</script>

<style scoped>
/* 样式内容 */
</style>
```

## 安装和运行

### 环境要求
- Node.js 14+
- HBuilderX 或 uni-app CLI

### 安装依赖
```bash
npm install
```

### 运行项目
```bash
# H5端
npm run dev:h5

# 微信小程序
npm run dev:mp-weixin

# App端
npm run dev:app
```

## 项目特色

### 1. 完整的业务流程
- 从产品浏览到支付的完整购物流程
- 健康档案管理和AI推荐系统
- 多模态交互体验

### 2. 现代化UI设计
- 渐变背景和卡片式布局
- 流畅的动画效果
- 移动端友好的交互设计

### 3. Vue3最佳实践
- 组合式API的合理使用
- 响应式数据管理
- 组件化开发

### 4. 多端适配
- 支持微信小程序、H5、App
- 响应式布局适配
- 统一的用户体验

## 注意事项

1. **图片资源**: 需要准备相应的图片资源放在 `static` 目录下
2. **API接口**: 当前使用模拟数据，实际开发需要对接后端API
3. **权限配置**: 需要配置相应的平台权限（如相机、相册等）
4. **测试**: 建议在不同设备和平台上进行测试

## 开发计划

- [x] 基础页面结构和导航
- [x] 首页和商城页面
- [x] 产品详情和购物车
- [x] 健康档案管理
- [x] AI智能推荐
- [x] 多模态对话
- [x] 个人中心和登录
- [ ] 订单管理页面
- [ ] 支付功能集成
- [ ] 后端API对接
- [ ] 数据持久化
- [ ] 性能优化

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 许可证

MIT License
