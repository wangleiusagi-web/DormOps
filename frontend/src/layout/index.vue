<!--
  バックエンド管理画面の共通レイアウトフレーム。
  構成：左サイドメニューバー＋上部ナビゲーションバー（ヘッダー）＋ブレッドクラム＋メインコンテンツエリア
  （Stage6 S02準拠。2026-06-22、ユーザー提示のモックアップ画像に合わせてビジュアルを再構成）。
  全画面（S03以降）はこのLayoutの<router-view>内に表示される。

  画像から再現した要素：
  - ヘッダー：深緑背景＋左側ロゴ（角丸アイコン＋システム名＋英語サブタイトル）＋右側に現在日時／ログイン者氏名／管理者バッジ
  - サイドバー：薄いベージュ系背景＋太字の非クリッカブルなグループ見出し（メイン／寮管理／入退寮管理／長期管理／費用管理／システム管理）
    でメニュー項目をグルーピングし、アクティブ項目は薄緑ハイライト
  - ヘッダー下にブレッドクラム（ホーム／〇〇）を追加

  注意：画像には寮費管理・備品管理・データ取り込み・ユーザー管理・システム設定等、本プロジェクトで
  まだ実装していない機能へのリンクが含まれているが、それらは追加しない（未実装画面への遷移不具合を防止するため）。
  サイドバーの項目自体は実装済みの範囲（メイン／寮管理（寮一覧）／空き室一覧／入退寮管理（入居者管理／
  入寮登録／入居履歴一覧）／長期管理（長期利用者）／費用管理（寮費一覧・寮コスト一覧、2026-06-24に実装。
  寮コスト一覧は06_課題一覧.md No.0048で追加）／備品管理（備品マスタ一覧・備品保管管理、2026-06-24に実装）／
  データ移行（Excel取込、2026-06-25に実装）／システム管理（操作ログ））に限定する。
  これでStage1〜7・01〜06の設計書に挙げられた全画面（S01〜S24）の実装が完了した。

  注意：「入退寮処理」という項目名は実際には入寮登録画面（/occupancy-history/new）にしか遷移せず、
  退寮処理は入居履歴一覧からの遷移であり実態と不一致だったため「入寮登録」に改名した
  （2026-06-23、06_課題一覧.md No.0005で確定）。

  注意：「入退寮履歴」という項目名は設計書（S10）・ルートメタ情報の「入居履歴一覧」と不一致だったため
  「入居履歴一覧」に改名した（2026-06-23、06_課題一覧.md No.0022で確定）。
-->
<template>
  <el-container class="layout-container">
    <!-- 左サイドメニューバー -->
    <el-aside width="230px" class="layout-aside">
      <div class="logo-area">
        <span class="logo-badge">
          <el-icon :size="20"><OfficeBuilding /></el-icon>
        </span>
        <div class="logo-text">
          <div class="logo-title">社員寮管理システム</div>
          <div class="logo-subtitle">DormOps</div>
        </div>
      </div>

      <el-menu :default-active="activeMenu" class="layout-menu" router>
        <!-- グループ見出し：メイン（非クリッカブル） -->
        <div class="menu-group-title">メイン</div>
        <el-menu-item index="/menu">
          <el-icon><HomeFilled /></el-icon>
          <span>ダッシュボード</span>
        </el-menu-item>

        <!-- グループ見出し：寮管理 -->
        <div class="menu-group-title">寮管理</div>
        <el-menu-item index="/dormitories">
          <el-icon><OfficeBuilding /></el-icon>
          <span>寮一覧</span>
        </el-menu-item>
        <el-menu-item index="/vacancies">
          <el-icon><House /></el-icon>
          <span>空き室一覧</span>
        </el-menu-item>

        <!-- グループ見出し：入退寮管理 -->
        <div class="menu-group-title">入退寮管理</div>
        <el-menu-item index="/employees">
          <el-icon><User /></el-icon>
          <span>入居者管理</span>
        </el-menu-item>
        <el-menu-item index="/occupancy-history/new">
          <el-icon><Switch /></el-icon>
          <span>入寮登録</span>
        </el-menu-item>
        <el-menu-item index="/occupancy-history">
          <el-icon><Tickets /></el-icon>
          <span>入居履歴一覧</span>
        </el-menu-item>

        <!-- グループ見出し：長期管理 -->
        <div class="menu-group-title">長期管理</div>
        <el-menu-item index="/long-term-residents">
          <el-icon><Clock /></el-icon>
          <span>長期利用者一覧</span>
        </el-menu-item>

        <!-- グループ見出し：費用管理（2026-06-24、06_課題一覧.md No.0048で新設。寮費一覧も同日実装） -->
        <div class="menu-group-title">費用管理</div>
        <el-menu-item index="/rent-fees">
          <el-icon><Wallet /></el-icon>
          <span>寮費一覧</span>
        </el-menu-item>
        <el-menu-item index="/dormitory-costs">
          <el-icon><Money /></el-icon>
          <span>寮コスト一覧</span>
        </el-menu-item>

        <!-- 備品管理：スコープ外のためメニューから非表示（2026-06-27、06_課題一覧.md No.0062）。
             コード・ルーティングは削除しない。再開時はv-if="false"を削除して復元する。 -->
        <template v-if="false">
          <div class="menu-group-title">備品管理</div>
          <el-menu-item index="/assets">
            <el-icon><Box /></el-icon>
            <span>備品マスタ一覧</span>
          </el-menu-item>
          <el-menu-item index="/asset-storage">
            <el-icon><Files /></el-icon>
            <span>備品保管管理</span>
          </el-menu-item>
        </template>

        <!-- グループ見出し：データ移行（2026-06-25に実装。Excel取込はS18から開始する一連の流れのため、
             サイドバーからは常にS18（アップロード）へ遷移する） -->
        <div class="menu-group-title">データ移行</div>
        <el-menu-item index="/excel-import/upload">
          <el-icon><Upload /></el-icon>
          <span>Excel取込</span>
        </el-menu-item>

        <!-- グループ見出し：システム管理 -->
        <div class="menu-group-title">システム管理</div>
        <el-menu-item index="/operation-logs">
          <el-icon><Document /></el-icon>
          <span>操作ログ</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 上部ナビゲーションバー -->
      <el-header class="layout-header">
        <div class="header-left">
          <span class="header-badge">
            <el-icon :size="22"><OfficeBuilding /></el-icon>
          </span>
          <div class="header-title-group">
            <div class="header-title">寮管理システム</div>
            <div class="header-subtitle">Dormitory Management System</div>
          </div>
        </div>
        <div class="header-right">
          <span class="header-datetime">{{ currentDateTime }}</span>
          <span class="header-user-name">{{ displayName }} 様</span>
          <el-tag class="header-role-badge" effect="dark" round>管理者</el-tag>
          <el-button class="logout-btn" link @click="handleLogout">ログアウト</el-button>
        </div>
      </el-header>

      <!-- ブレッドクラム：業務名／画面名形式（2026-06-23、06_課題一覧.md No.23で固定文字列「ホーム」から変更） -->
      <div class="breadcrumb-area">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>{{ currentGroup }}</el-breadcrumb-item>
          <el-breadcrumb-item v-if="route.path !== '/menu'">{{ currentTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- メインコンテンツエリア -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import { formatDateTime } from '@/utils/date'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const displayName = computed(() => userStore.displayName)
const currentTitle = computed(() => route.meta?.title || '社員寮管理システム')
const currentGroup = computed(() => route.meta?.group || 'メイン')

// ヘッダー右側の現在日時表示（リアルタイム時計：1分ごとに更新。要件上はリアルタイムでなくても可だが、
// 画面を開いたままでも表示が古くならないよう簡易タイマーを設ける）
const currentDateTime = ref(formatDateTime(new Date()))
let clockTimer = null

onMounted(() => {
  clockTimer = setInterval(() => {
    currentDateTime.value = formatDateTime(new Date())
  }, 60000)
})

onUnmounted(() => {
  if (clockTimer) {
    clearInterval(clockTimer)
  }
})

// サイドメニューのハイライト対象（子ルートの場合は親階層のメニューをハイライトする）
const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/dormitories') || path.startsWith('/rooms')) {
    return '/dormitories'
  }
  if (path.startsWith('/dormitory-costs')) {
    return '/dormitory-costs'
  }
  if (path.startsWith('/excel-import')) {
    return '/excel-import/upload'
  }
  if (path.startsWith('/employees')) {
    return '/employees'
  }
  if (path === '/occupancy-history/new') {
    return '/occupancy-history/new'
  }
  if (path.startsWith('/occupancy-history')) {
    return '/occupancy-history'
  }
  return path
})

/**
 * ログアウト処理：確認ダイアログ→API呼び出し→ログイン画面へ遷移。
 */
async function handleLogout() {
  try {
    await ElMessageBox.confirm('ログアウトしますか？', '確認', {
      confirmButtonText: 'OK',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await userStore.logout()
  } catch {
    // logoutApiが失敗してもクライアント側の認証情報は破棄済みのため画面遷移は継続する
  }
  ElMessage.success('ログアウトしました')
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

/* ===== サイドバー：薄いベージュ・グレー系背景 ===== */
.layout-aside {
  background-color: var(--dormops-sidebar-bg);
  border-right: 1px solid #e2dcc9;
  overflow-y: auto;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  border-bottom: 1px solid #e2dcc9;
}

.logo-badge {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background-color: var(--dormops-primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-text {
  line-height: 1.3;
  overflow: hidden;
}

.logo-title {
  font-size: 14px;
  font-weight: 700;
  color: #303133;
  white-space: nowrap;
}

.logo-subtitle {
  font-size: 11px;
  color: #909399;
  white-space: nowrap;
}

.layout-menu {
  background-color: transparent;
  border-right: none;
}

/* el-menuデフォルトの右枠線を打ち消し、layout-asideのborder-rightのみで境界を表現する（二重線防止） */
.layout-aside :deep(.el-menu) {
  border-right: none;
  background-color: transparent;
}

.layout-aside :deep(.el-menu-item) {
  color: #303133;
  background-color: transparent;
  margin: 2px 8px;
  border-radius: 4px;
  height: 42px;
}

.layout-aside :deep(.el-menu-item:hover) {
  background-color: var(--dormops-sidebar-active-bg);
}

/* アクティブな項目は薄緑のハイライト背景＋濃い緑文字 */
.layout-aside :deep(.el-menu-item.is-active) {
  background-color: var(--dormops-sidebar-active-bg);
  color: var(--dormops-primary-dark);
  font-weight: 700;
}

/* グループ見出し：太字の非クリッカブルなセクション見出し */
.menu-group-title {
  padding: 14px 20px 6px;
  font-size: 12px;
  font-weight: 700;
  color: #8a8166;
  letter-spacing: 0.5px;
}

/* ===== ヘッダー：深緑背景 ===== */
.layout-header {
  height: 60px;
  background-color: var(--dormops-primary);
  border-bottom: 1px solid var(--dormops-primary-dark);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-badge {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background-color: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.header-title-group {
  line-height: 1.3;
}

.header-title {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
}

.header-subtitle {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.75);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-datetime {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
}

.header-user-name {
  font-size: 14px;
  color: #fff;
}

.header-role-badge {
  background-color: rgba(255, 255, 255, 0.2);
  border: none;
  color: #fff;
}

.logout-btn {
  color: #fff;
}

.logout-btn:hover {
  color: #e3f1ea;
}

/* ===== ブレッドクラム ===== */
.breadcrumb-area {
  height: 40px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
