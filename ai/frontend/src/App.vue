<template>
  <div class="app">
    <header class="header">
      <h1>👁️ 全球去中心化眼健康平台</h1>
      <p class="subtitle">AI 眼部健康分析（仅供参考，非医疗诊断）</p>
    </header>
    <router-view />
  </div>
</template>

<script setup lang="ts">
// 主应用组件
</script>

<style scoped>
.header {
  text-align: center;
  color: white;
  margin-bottom: 30px;
}

.header h1 {
  font-size: 2.5em;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 1.1em;
  opacity: 0.9;
}
</style>


