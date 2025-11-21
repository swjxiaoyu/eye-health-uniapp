import App from './App.vue'
// uniApp Vue 3 必须使用 createSSRApp
import { createSSRApp } from 'vue'

export function createApp() {
  const app = createSSRApp(App)
  return {
    app
  }
}
