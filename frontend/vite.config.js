import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// DormOps（社員寮管理システム）フロントエンド Vite設定
// 技術スタック：Vue3 + Vite + Axios + Element-Plus + Echarts（PCデスクトップ向け管理画面専用）
export default defineConfig({
  plugins: [
    vue(),
    // Element Plusのコンポーネント・APIを自動インポートする（手動importの記述漏れ防止）
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: false
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: false
    })
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    // バックエンド（8081番ポート）と衝突しないよう、開発サーバーは3000番台に固定する
    host: '127.0.0.1',
    port: 3000,
    strictPort: true,
    open: false
  }
})
