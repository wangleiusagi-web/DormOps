<!--
  S04 寮登録・編集画面（/dormitories/new、/dormitories/:id/edit）
  対応API：POST /api/dormitories、PUT /api/dormitories/{id}、GET /api/dormitories/{id}
  バリデーション：04_画面詳細設計書.md S04に対応
    - 寮名称：必須、最大100文字
    - 住所：必須、最大255文字
    - 間取り：任意、最大50文字
    - 寮種別：必須。編集時、当該寮に有効な入居履歴が1件以上ある場合は選択不可
      （GET /api/dormitories/{id} の dormitoryTypeChangeable===false で判定。02-2.4の制約に対応）
    - 備考：任意、最大500文字

  家賃・管理費は2026-06-24、06_課題一覧.md No.0037で本画面に追加したが、No.0048で「寮の基本情報は
  不変だが家賃・管理費は変動し得る」との設計見直しにより寮一覧/編集画面から削除し、（寮＋対象年月）
  単位で管理する寮コスト管理（S23/S24、`views/dormitoryCost/`）に分離した。
-->
<template>
  <div class="form-page-card">
    <h3>{{ isEdit ? '寮編集' : '寮新規登録' }}</h3>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="140px"
      style="max-width: 560px"
    >
      <el-form-item label="寮名称" prop="dormitoryName">
        <el-input v-model="form.dormitoryName" placeholder="例：豊洲C寮" maxlength="100" show-word-limit />
      </el-form-item>

      <el-form-item label="住所" prop="address">
        <el-input v-model="form.address" placeholder="住所を入力" maxlength="255" show-word-limit />
      </el-form-item>

      <el-form-item label="間取り" prop="layout">
        <el-input v-model="form.layout" placeholder="例：3DK" maxlength="50" show-word-limit />
      </el-form-item>

      <el-form-item label="寮種別" prop="dormitoryType">
        <el-radio-group v-model="form.dormitoryType" :disabled="dormitoryTypeLocked">
          <el-radio :value="DORMITORY_TYPE.MALE">男性寮</el-radio>
          <el-radio :value="DORMITORY_TYPE.FEMALE">女性寮</el-radio>
        </el-radio-group>
        <div v-if="dormitoryTypeLocked" class="field-warning">
          入居履歴が存在するため寮種別は変更できません
        </div>
      </el-form-item>

      <el-form-item label="備考" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          placeholder="備考を入力（任意）"
          maxlength="500"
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
  getDormitoryDetailApi,
  createDormitoryApi,
  updateDormitoryApi
} from '@/api/dormitory'
import { DORMITORY_TYPE } from '@/utils/constants'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

// 編集時、当該寮に有効な入居履歴がある場合は寮種別を変更不可にする
// GET /api/dormitories/{id} のレスポンス dormitoryTypeChangeable（boolean、2026-06-23追加）が
// false の場合にロックする（02-2.4の制約をそのまま反映）。
const dormitoryTypeLocked = ref(false)

const form = reactive({
  dormitoryName: '',
  address: '',
  layout: '',
  dormitoryType: DORMITORY_TYPE.MALE,
  remark: ''
})

const rules = {
  dormitoryName: [
    { required: true, message: '寮名称を入力してください', trigger: 'blur' },
    { max: 100, message: '100文字以内で入力してください', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '住所を入力してください', trigger: 'blur' },
    { max: 255, message: '255文字以内で入力してください', trigger: 'blur' }
  ],
  layout: [{ max: 50, message: '50文字以内で入力してください', trigger: 'blur' }],
  dormitoryType: [{ required: true, message: '寮種別を選択してください', trigger: 'change' }],
  remark: [{ max: 500, message: '500文字以内で入力してください', trigger: 'blur' }]
}

/** 編集時：詳細データを取得してフォームに反映する */
async function fetchDetail() {
  const res = await getDormitoryDetailApi(route.params.id)
  Object.assign(form, res.data)
  dormitoryTypeLocked.value = res.data.dormitoryTypeChangeable === false
}

/** 保存処理：バリデーション→新規登録or更新API呼び出し→一覧へ遷移 */
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateDormitoryApi(route.params.id, form)
      ElMessage.success('更新しました')
    } else {
      await createDormitoryApi(form)
      ElMessage.success('登録しました')
    }
    router.push('/dormitories')
  } finally {
    submitting.value = false
  }
}

/** キャンセル：確認なしで一覧へ戻る（フォーム破棄） */
function handleCancel() {
  router.push('/dormitories')
}

onMounted(() => {
  if (isEdit.value) {
    fetchDetail()
  }
})
</script>

<style scoped>
.field-warning {
  color: #e6a23c;
  font-size: 12px;
  margin-top: 4px;
}
</style>
