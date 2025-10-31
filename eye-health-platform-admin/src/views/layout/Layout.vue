<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const collapsed = ref(false)
const menuClick = (path) => router.push(path)
const logout = () => {
  localStorage.removeItem('admin_token')
  router.push({ name: 'login' })
}
</script>

<template>
  <div class="layout full-height">
    <el-container class="full-height">
      <el-aside :width="collapsed ? '64px' : '220px'" style="background: linear-gradient(180deg, #27ae60, #229954); color: #fff;">
        <div style="padding:16px; font-weight: 700; text-align:center;">眼健康平台</div>
        <el-menu
          :default-active="$route.name"
          class="el-menu-vertical-demo"
          background-color="transparent"
          text-color="#fff"
          active-text-color="#fff"
        >
          <el-menu-item index="dashboard" @click="menuClick('/')">📊 数据概览</el-menu-item>
          <el-menu-item index="users" @click="menuClick('/users')">👥 用户管理</el-menu-item>
          <el-menu-item index="goods" @click="menuClick('/goods')">🛍️ 商品管理</el-menu-item>
          <el-menu-item index="orders" @click="menuClick('/orders')">📦 订单管理</el-menu-item>
          <el-menu-item index="coupons" @click="menuClick('/coupons')">🎟️ 优惠券管理</el-menu-item>
          <el-menu-item index="health" @click="menuClick('/health')">📋 健康档案</el-menu-item>
          <el-menu-item index="settings" @click="menuClick('/settings')">⚙️ 系统设置</el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header style="background:#fff; border-bottom:1px solid #eee; display:flex; align-items:center; justify-content:space-between;">
          <div style="display:flex; align-items:center; gap:12px;">
            <el-button link @click="collapsed = !collapsed">≡</el-button>
            <div style="font-weight:600;">{{$route.meta.title || '数据概览'}}</div>
          </div>
          <div>
            <el-button type="primary" @click="logout">退出登录</el-button>
          </div>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<style scoped>
.layout {
  width: 100vw;
  height: 100vh;
}
.layout :deep(.el-container) {
  height: 100%;
}
.layout :deep(.el-main) {
  padding: 16px;
  overflow: auto;
  background: #f5f7fa;
}
.layout :deep(.el-menu-item.is-active) {
  background: rgba(255,255,255,0.2);
}
</style>

