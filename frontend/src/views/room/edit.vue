<!--
  S06 部屋登録・編集画面（/rooms/new、/rooms/:id/edit）
  対応API：POST /api/rooms、PUT /api/rooms/{id}、GET /api/rooms/{id}
  バリデーション：04_画面詳細設計書.md S06に対応
    - 部屋名称：必須、最大100文字
    - 部屋面積：任意、数値、0より大きい値、小数2桁まで
    - 定員：必須、整数、1以上
    - 日額基準料金：必須、数値、0以上（2026-06-23確定。2026-06-24、06_課題一覧.md No.0044で「月額基準料金」から改名）
    - エアコン設置有無：チェックボックス、デフォルト未チェック（2026-06-23追加確定）
-->
<template>
  <div class="form-page-card">
    <h3>{{ isEdit ? '部屋編集' : '部屋新規登録' }}</h3>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="160px"
      style="max-width: 560px"
    >
      <el-form-item label="所属する寮">
        <span class="dormitory-display">{{ dormitoryName || '-' }}</span>
      </el-form-item>

      <el-form-item label="部屋名称" prop="roomName">
        <el-input
          v-model="form.roomName"
          placeholder="例：洋室／手前洋室／中和室／小和室／小部屋"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="部屋面積（㎡）" prop="area">
        <el-input-number
          v-model="form.area"
          :min="0.01"
          :precision="2"
          :step="0.5"
          controls-position="right"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="定員" prop="capacity">
        <el-input-number
          v-model="form.capacity"
          :min="1"
          :precision="0"
          controls-position="right"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="日額基準料金（円）" prop="dailyBaseRent">
        <el-input-number
          v-model="form.dailyBaseRent"
          :min="0"
          :precision="0"
          :step="100"
          controls-position="right"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="エアコン設置有無">
        <el-checkbox v-model="hasAirconChecked">エアコンあり</el-checkbox>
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
import { getRoomDetailApi, createRoomApi, updateRoomApi } from '@/api/room'
import { getDormitoryDetailApi } from '@/api/dormitory'
import { AIRCON_STATUS } from '@/utils/constants'
import { validatePositiveNumber, validateNonNegativeNumber, validatePositiveInteger } from '@/utils/validators'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const dormitoryName = ref('')

const isEdit = computed(() => !!route.params.id)

// 新規登録時は一覧画面からクエリで渡された寮IDを使用し、編集時は詳細取得結果のdormitoryIdを使用する
const form = reactive({
  dormitoryId: route.query.dormitoryId ? Number(route.query.dormitoryId) : null,
  roomName: '',
  area: null,
  capacity: 1,
  dailyBaseRent: null,
  hasAircon: AIRCON_STATUS.NONE
})

// エアコンチェックボックス（0/1の数値とboolean UIの橋渡し用computed）
const hasAirconChecked = computed({
  get: () => form.hasAircon === AIRCON_STATUS.EQUIPPED,
  set: (val) => {
    form.hasAircon = val ? AIRCON_STATUS.EQUIPPED : AIRCON_STATUS.NONE
  }
})

const rules = {
  roomName: [
    { required: true, message: '部屋名称を入力してください', trigger: 'blur' },
    { max: 100, message: '100文字以内で入力してください', trigger: 'blur' }
  ],
  area: [{ validator: validatePositiveNumber, trigger: 'blur' }],
  capacity: [{ validator: validatePositiveInteger, trigger: 'blur' }],
  dailyBaseRent: [
    { required: true, message: '日額基準料金を入力してください', trigger: 'blur' },
    { validator: validateNonNegativeNumber, trigger: 'blur' }
  ]
}

/** 寮名称（表示専用項目）を取得する */
async function fetchDormitoryName(dormitoryId) {
  if (!dormitoryId) return
  const res = await getDormitoryDetailApi(dormitoryId)
  dormitoryName.value = res.data.dormitoryName
}

/** 編集時：詳細データを取得してフォームに反映する */
async function fetchDetail() {
  const res = await getRoomDetailApi(route.params.id)
  Object.assign(form, res.data)
  await fetchDormitoryName(form.dormitoryId)
}

/** 保存処理 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (!form.dormitoryId) {
    ElMessage.error('所属する寮が特定できません。寮一覧から部屋一覧経由で新規登録してください')
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateRoomApi(route.params.id, form)
      ElMessage.success('更新しました')
    } else {
      await createRoomApi(form)
      ElMessage.success('登録しました')
    }
    router.push(`/dormitories/${form.dormitoryId}/rooms`)
  } finally {
    submitting.value = false
  }
}

/** キャンセル：所属する寮の部屋一覧へ戻る */
function handleCancel() {
  if (form.dormitoryId) {
    router.push(`/dormitories/${form.dormitoryId}/rooms`)
  } else {
    router.push('/dormitories')
  }
}

onMounted(async () => {
  if (isEdit.value) {
    await fetchDetail()
  } else {
    await fetchDormitoryName(form.dormitoryId)
  }
})
</script>

<style scoped>
.dormitory-display {
  font-weight: 500;
  color: #303133;
}
</style>
