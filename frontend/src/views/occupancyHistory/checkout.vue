<!--
  S11 退寮処理画面（/occupancy-history/:id/checkout）
  対応API：PUT /api/occupancy-histories/{id}/checkout
  対象情報表示エリア（社員氏名／寮名称／部屋名称／入寮日）は
  GET /api/occupancy-histories/{id}（2026-06-23追加）から取得する。
  対象が存在しない・論理削除済みの場合（code=404）はエラーメッセージを表示しS10へ戻る。

  バリデーション：04_画面詳細設計書.md S11に対応
    - 退寮日：必須、日付形式、対象の入寮日以降であること
    - 退寮理由：任意、最大255文字
  確定後はS16（退去時備品処理画面）へ自動遷移する（2026-06-24、S16実装に伴い接続。それ以前は
  S16未実装のため入居履歴一覧（S10）へ遷移していた）。
-->
<template>
  <div class="form-page-card">
    <h3>退寮処理</h3>

    <!-- 区域1：対象情報表示エリア -->
    <el-descriptions :column="2" border style="margin-bottom: 24px">
      <el-descriptions-item label="社員氏名">{{ target.employeeName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="寮名称">{{ target.dormitoryName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="部屋名称">{{ target.roomName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="入寮日">{{ target.moveInDate || '-' }}</el-descriptions-item>
    </el-descriptions>

    <!-- 区域2：入力フォーム -->
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 480px">
      <el-form-item label="退寮日" prop="moveOutDate">
        <el-date-picker
          v-model="form.moveOutDate"
          type="date"
          placeholder="退寮日を選択"
          value-format="YYYY-MM-DD"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="退寮理由" prop="moveOutReason">
        <el-input v-model="form.moveOutReason" placeholder="任意" maxlength="255" show-word-limit />
      </el-form-item>
    </el-form>

    <!-- 区域3：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        退寮確定して備品処理へ進む
      </el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOccupancyHistoryDetailApi, checkoutOccupancyHistoryApi } from '@/api/occupancyHistory'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)

const target = reactive({
  employeeName: '',
  dormitoryName: '',
  roomName: '',
  moveInDate: ''
})

const form = reactive({
  moveOutDate: '',
  moveOutReason: ''
})

const rules = {
  moveOutDate: [
    { required: true, message: '退寮日を入力してください', trigger: 'change' },
    {
      validator: (_rule, value, callback) => {
        if (value && target.moveInDate && value < target.moveInDate) {
          callback(new Error('退寮日は入寮日以降の日付にしてください'))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ],
  moveOutReason: [{ max: 255, message: '255文字以内で入力してください', trigger: 'blur' }]
}

/**
 * 対象の入居履歴情報を取得する。存在しない場合（code=404）はS10へ戻る。
 * エラーメッセージはAxiosレスポンスインターセプター（utils/request.js）が共通表示するため、
 * ここでは重複通知せず画面遷移のみ行う。
 */
async function fetchTarget() {
  try {
    const res = await getOccupancyHistoryDetailApi(route.params.id)
    Object.assign(target, res.data)
  } catch {
    router.push('/occupancy-history')
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await checkoutOccupancyHistoryApi(route.params.id, form)
    ElMessage.success('退寮確定が完了しました')
    router.push(`/occupancy-history/${route.params.id}/asset-disposition`)
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.push('/occupancy-history')
}

onMounted(() => {
  fetchTarget()
})
</script>
