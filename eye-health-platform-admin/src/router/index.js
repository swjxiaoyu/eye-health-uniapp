import { createRouter, createWebHistory } from 'vue-router'

const Login = () => import('../views/auth/Login.vue')
const Register = () => import('../views/auth/Register.vue')
const Layout = () => import('../views/layout/Layout.vue')
const Dashboard = () => import('../views/dashboard/Dashboard.vue')
const Users = () => import('../views/users/Users.vue')
const Goods = () => import('../views/goods/Goods.vue')
const Orders = () => import('../views/orders/Orders.vue')
const Coupons = () => import('../views/coupons/Coupons.vue')
const HealthArchives = () => import('../views/health/HealthArchives.vue')
const Settings = () => import('../views/settings/Settings.vue')
const GoodsReviews = () => import('../views/goods/GoodsReviews.vue')
const GoodsCategories = () => import('../views/goods/GoodsCategories.vue')
const SupplyChain = () => import('../views/goods/SupplyChain.vue')
const ChatHistory = () => import('../views/ai/ChatHistory.vue')
const Banners = () => import('../views/banners/Banners.vue')

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', name: 'login', component: Login, meta: { public: true } },
    { path: '/register', name: 'register', component: Register, meta: { public: true } },
    {
      path: '/',
      component: Layout,
      children: [
        { path: '', name: 'dashboard', component: Dashboard, meta: { title: '数据概览' } },
        { path: 'users', name: 'users', component: Users, meta: { title: '用户管理' } },
        { path: 'goods', name: 'goods', component: Goods, meta: { title: '商品管理' } },
        { path: 'orders', name: 'orders', component: Orders, meta: { title: '订单管理' } },
        { path: 'coupons', name: 'coupons', component: Coupons, meta: { title: '优惠券管理' } },
        { path: 'health', name: 'health', component: HealthArchives, meta: { title: '健康档案' } },
        { path: 'goods/reviews', name: 'goods-reviews', component: GoodsReviews, meta: { title: '商品评价' } },
        { path: 'goods/categories', name: 'goods-categories', component: GoodsCategories, meta: { title: '商品分类' } },
        { path: 'goods/supply-chain', name: 'supply-chain', component: SupplyChain, meta: { title: '添加溯源环节' } },
        { path: 'banners', name: 'banners', component: Banners, meta: { title: '轮播图管理' } },
        { path: 'ai/chat', name: 'chat-history', component: ChatHistory, meta: { title: 'AI聊天记录' } },
        { path: 'settings', name: 'settings', component: Settings, meta: { title: '系统设置' } },
      ],
    },
  ],
})

// 简单路由守卫（基于本地 token）
router.beforeEach((to, _from, next) => {
  if (to.meta.public) return next()
  const token = localStorage.getItem('admin_token')
  if (!token) return next({ name: 'login' })
  next()
})

export default router
