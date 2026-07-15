import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // 🌟 引入 @ 符号作为 src 目录的绝对路径别名
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173, // 前端默认端口
    proxy: {
      // 🌟 开启反向代理：拦截所有以 /api 开头的请求，无缝转发给后端 8080
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 将请求路径中的 /api 保持原样传递（因为我们后端的 @RequestMapping 确实是以 /api 开头的）
        rewrite: (path) => path
      }
    }
  }
})