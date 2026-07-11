/**
 * グローバルエントリー設定。
 * Vue3アプリケーションの初期化、Pinia・Router・Element Plus（アイコン）の登録を行う。
 * Element Plusのコンポーネント・APIはvite.config.jsのunplugin-auto-import/unplugin-vue-components
 * により自動インポートされるため、ここでの一括importは不要。
 *
 * ただし`ElMessageBox`/`ElMessage`等、<script setup>内でJS関数として直接呼び出すAPI
 * （テンプレートに<el-xxx>タグとして書かないもの）は、unplugin-vue-componentsの
 * テンプレート走査によるCSS自動インポートの対象外となり、スタイル無しの素のHTMLとして
 * body末尾に追加されてしまう（2026-06-23、ログアウト確認ダイアログで発覚）。
 * 全コンポーネントのCSSを一括で読み込み、この種の漏れを根絶する。
 */
import { createApp } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
// Noto Sans JP（日本語業務システムの標準的な書体）。CDN非依存でnpmパッケージから直接読み込む。
// 通常（400）・太字（700）のみ読み込み、日本語フォントの全ウェイト読み込みによる
// 初回表示の遅延を避ける（global.cssのフォントスタックと対応させること）。
import '@fontsource/noto-sans-jp/400.css'
import '@fontsource/noto-sans-jp/700.css'
import App from './App.vue'
import router from './router'
import pinia from './store'
import '@/assets/styles/global.css'

const app = createApp(App)

// Element Plusアイコンをグローバル登録する（layout/index.vue等で使用）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)

app.mount('#app')
