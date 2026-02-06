import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:9000',
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\/api/, '') // 不需要 rewrite，因为 Gateway 路由配置了 StripPrefix
        // Gateway 配置: Path=/api/user/**, StripPrefix=1.
        // 请求 /api/user/login -> Gateway -> StripPrefix -> /user/login -> tms-user. Correct.
      }
    }
  }
})
