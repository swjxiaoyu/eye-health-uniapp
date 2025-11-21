<template>
  <div id="app" class="app-container">
    <ParticlesBackground />
    <div class="content-wrapper">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import ParticlesBackground from '@/components/ParticlesBackground.vue'
</script>

<style>
#app {
  position: relative;
  min-height: 100vh;
  background: #0a0e1a;
  overflow-x: hidden;
}

.app-container {
  position: relative;
  z-index: 1;
}

.content-wrapper {
  position: relative;
  z-index: 100;
  min-height: 100vh;
  width: 100%;
  color: #e8eef5 !important;
}
</style>











