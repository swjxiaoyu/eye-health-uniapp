import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [uni()],
  build: {
    // 禁用代码分割，避免打包问题
    cssCodeSplit: false,
    rollupOptions: {
      output: {
        // 禁用代码分割
        manualChunks: undefined
        // 注意：不要使用 inlineDynamicImports: true
        // 这会导致页面文件无法正确生成
      }
    },
    // 增加 chunk 大小限制
    chunkSizeWarningLimit: 2000
  },
  // 优化依赖
  optimizeDeps: {
    exclude: ['@element-plus/icons-vue']
  }
})


