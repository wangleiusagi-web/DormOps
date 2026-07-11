<!--
  S24 寮コスト登録・編集画面（/dormitory-costs/new、/dormitory-costs/:id/edit）
  対応API：POST /api/dormitory-costs、PUT /api/dormitory-costs/{id}、GET /api/dormitory-costs/{id}、
           GET /api/dormitory-costs（dormitoryId＋size=1で直近月のデータを取得する目的で再利用）
  2026-06-24、06_課題一覧.md No.0048で新設。
  バリデーション：04_画面詳細設計書.md S24に対応
    - 寮：必須。編集時は変更不可（dormitoryId＋targetYearMonthの一意制約のため）
    - 対象年月：必須、yyyy-MM形式。新規登録時の初期値は当月（2026-06-25、06_課題一覧.md No.0057）。
      編集時は変更不可。同一寮・同一対象年月の組が既に存在する場合はエラー
    - 家賃：必須、数値、0以上。管理費：任意、数値、0以上（2026-06-25、No.0058。寮選択時に当該寮の
      直近月のデータを取得し、存在する場合はいずれもデフォルト値として設定する。編集は可能。
      直近月のデータが無い場合は空欄のまま）
    - 電気費／水道費／その他費用：任意、数値、0以上。デフォルト値は設定しないが、寮選択時に直近月の
      データが存在する場合は入力欄の横に参考値として表示する（No.0058、変動が大きいためデフォルト化しない）
    - 備考：任意、最大255文字
-->
<template>
  <div class="form-page-card">
    <h3>{{ isEdit ? '寮コスト編集' : '寮コスト新規登録' }}</h3>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="140px"
      style="max-width: 560px"
    >
      <el-form-item label="寮" prop="dormitoryId">
        <el-select
          v-model="form.dormitoryId"
          placeholder="寮を選択"
          style="width: 320px"
          :disabled="isEdit"
          @change="handleDormitoryChange"
        >
          <el-option
            v-for="dorm in dormitoryOptions"
            :key="dorm.id"
            :label="dorm.dormitoryName"
            :value="dorm.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="対象年月" prop="targetYearMonth">
        <el-date-picker
          v-model="form.targetYearMonth"
          type="month"
          placeholder="対象年月を選択"
          value-format="YYYY-MM"
          :disabled="isEdit"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="家賃（円）" prop="rent">
        <el-input-number
          v-model="form.rent"
          :min="0"
          :precision="0"
          :step="1000"
          controls-position="right"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="管理費（円）" prop="managementFee">
        <el-input-number
          v-model="form.managementFee"
          :min="0"
          :precision="0"
          :step="100"
          controls-position="right"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="電気費（円）" prop="electricityFee">
        <el-input-number
          v-model="form.electricityFee"
          :min="0"
          :precision="0"
          :step="100"
          controls-position="right"
          style="width: 220px"
        />
        <span v-if="latestReference.electricityFee != null" class="reference-text">
          参考（直近月）：{{ formatAmount(latestReference.electricityFee) }}円
        </span>
      </el-form-item>

      <el-form-item label="水道費（円）" prop="waterFee">
        <el-input-number
          v-model="form.waterFee"
          :min="0"
          :precision="0"
          :step="100"
          controls-position="right"
          style="width: 220px"
        />
        <span v-if="latestReference.waterFee != null" class="reference-text">
          参考（直近月）：{{ formatAmount(latestReference.waterFee) }}円
        </span>
      </el-form-item>

      <el-form-item label="その他費用（円）" prop="otherFee">
        <el-input-number
          v-model="form.otherFee"
          :min="0"
          :precision="0"
          :step="100"
          controls-position="right"
          style="width: 220px"
        />
        <span v-if="latestReference.otherFee != null" class="reference-text">
          参考（直近月）：{{ formatAmount(latestReference.otherFee) }}円
        </span>
      </el-form-item>

      <el-form-item label="備考" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          placeholder="備考を入力（任意）"
          maxlength="255"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <div class="form-actions">
      <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getDormitoryCostListApi,
  getDormitoryCostDetailApi,
  createDormitoryCostApi,
  updateDormitoryCostApi
} from '@/api/dormitoryCost'
import { getDormitoryListApi } from '@/api/dormitory'
import { validateNonNegativeNumber, validateOptionalNonNegativeNumber } from '@/utils/validators'
import { formatAmount } from '@/utils/format'
import { formatYearMonth } from '@/utils/date'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const dormitoryOptions = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  dormitoryId: null,
  // 対象年月の初期値は当月（新規登録時のみ。2026-06-25、06_課題一覧.md No.0057）
  targetYearMonth: isEdit.value ? '' : formatYearMonth(new Date()),
  rent: null,
  managementFee: null,
  electricityFee: null,
  waterFee: null,
  otherFee: null,
  remark: ''
})

// 選択中の寮の直近月の電気費・水道費・その他費用（参考表示のみ、デフォルト値としては設定しない。
// 2026-06-25、06_課題一覧.md No.0058）
const latestReference = reactive({
  electricityFee: null,
  waterFee: null,
  otherFee: null
})

const rules = {
  dormitoryId: [{ required: true, message: '寮を選択してください', trigger: 'change' }],
  targetYearMonth: [{ required: true, message: '対象年月を選択してください', trigger: 'change' }],
  rent: [
    { required: true, message: '家賃を入力してください', trigger: 'blur' },
    { validator: validateNonNegativeNumber, trigger: 'blur' }
  ],
  managementFee: [{ validator: validateOptionalNonNegativeNumber, trigger: 'blur' }],
  electricityFee: [{ validator: validateOptionalNonNegativeNumber, trigger: 'blur' }],
  waterFee: [{ validator: validateOptionalNonNegativeNumber, trigger: 'blur' }],
  otherFee: [{ validator: validateOptionalNonNegativeNumber, trigger: 'blur' }],
  remark: [{ max: 255, message: '255文字以内で入力してください', trigger: 'blur' }]
}

async function fetchDormitoryOptions() {
  const res = await getDormitoryListApi({ page: 1, size: 1000 })
  dormitoryOptions.value = res.data.list
}

/**
 * 寮選択時、当該寮の直近月の寮コストを取得する（新規登録時のみ。編集時は寮選択不可のため発火しない）。
 * 家賃・管理費は直近月の値をデフォルト値として入力欄に設定する（編集可能）。
 * 電気費・水道費・その他費用は変動が大きいため、デフォルト値にはせず参考値として別表示する。
 * 直近月のデータが無い場合は、いずれもクリアする（前回選択した寮の値を引き継がないようにする）。
 */
async function handleDormitoryChange(dormitoryId) {
  form.rent = null
  form.managementFee = null
  latestReference.electricityFee = null
  latestReference.waterFee = null
  latestReference.otherFee = null

  if (!dormitoryId) return

  const res = await getDormitoryCostListApi({ dormitoryId, page: 1, size: 1 })
  const latest = res.data.list[0]
  if (!latest) return

  form.rent = latest.rent
  form.managementFee = latest.managementFee
  latestReference.electricityFee = latest.electricityFee
  latestReference.waterFee = latest.waterFee
  latestReference.otherFee = latest.otherFee
}

/** 編集時：詳細データを取得してフォームに反映する */
async function fetchDetail() {
  const res = await getDormitoryCostDetailApi(route.params.id)
  Object.assign(form, res.data)
}

/** 保存処理：バリデーション→新規登録or更新API呼び出し→一覧へ遷移 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateDormitoryCostApi(route.params.id, form)
      ElMessage.success('更新しました')
    } else {
      await createDormitoryCostApi(form)
      ElMessage.success('登録しました')
    }
    router.push('/dormitory-costs')
  } finally {
    submitting.value = false
  }
}

/** キャンセル：確認なしで一覧へ戻る（フォーム破棄） */
function handleCancel() {
  router.push('/dormitory-costs')
}

onMounted(async () => {
  await fetchDormitoryOptions()
  if (isEdit.value) {
    await fetchDetail()
  }
})
</script>

<style scoped>
/* 直近月の参考値表示（2026-06-25、06_課題一覧.md No.0058） */
.reference-text {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}
</style>
