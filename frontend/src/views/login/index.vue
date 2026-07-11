<!--
  S01 ログイン画面（/login）
  対応API：POST /api/auth/login
  バリデーション：04_画面詳細設計書.md S01に対応
    - ログインID：必須
    - パスワード：必須
    - サーバー側認証エラー時：「ログインIDまたはパスワードが正しくありません」
-->
<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-title">社員寮管理システム</div>
      <div class="login-subtitle">DormOps 管理者ログイン</div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-position="top"
        @keyup.enter="handleLogin"
      >
        <el-form-item label="ログインID" prop="loginId">
          <el-input
            v-model="loginForm.loginId"
            placeholder="ログインIDを入力"
            clearable
          />
        </el-form-item>

        <el-form-item label="パスワード" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="パスワードを入力"
            show-password
          />
        </el-form-item>

        <!-- エラーメッセージ表示領域：認証失敗時のみ表示 -->
        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          show-icon
          :closable="false"
          class="login-error"
        />

        <el-form-item>
          <el-button
            type="primary"
            class="login-button"
            :loading="loading"
            @click="handleLogin"
          >
            ログイン
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')

const loginForm = reactive({
  loginId: '',
  password: ''
})

// バリデーションルール（04_画面詳細設計書.md S01準拠）
const loginRules = {
  loginId: [{ required: true, message: 'ログインIDを入力してください', trigger: 'blur' }],
  password: [{ required: true, message: 'パスワードを入力してください', trigger: 'blur' }]
}

/**
 * ログイン処理：フォームバリデーション→API呼び出し→成功時はメニュー画面へ遷移。
 */
async function handleLogin() {
  errorMessage.value = ''
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('ログインに成功しました')
    router.push('/menu')
  } catch (err) {
    // request.jsのレスポンスインターセプターでcode=401以外のエラーは共通メッセージ表示済みだが、
    // ログイン画面では専用のエラー表示領域にも明示する（Stage6 S01の要素分解に対応）
    errorMessage.value = err.message || 'ログインIDまたはパスワードが正しくありません'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #304156 100%);
}

.login-card {
  width: 420px;
  padding: 12px 8px;
}

.login-title {
  text-align: center;
  font-size: 22px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.login-subtitle {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin-bottom: 24px;
}

.login-button {
  width: 100%;
}

.login-error {
  margin-bottom: 16px;
}
</style>
