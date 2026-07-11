<!--
  S08 入居者登録・編集画面（/employees/new、/employees/:id/edit）
  対応API：POST /api/employees、PUT /api/employees/{id}、GET /api/employees/{id}
  バリデーション：04_画面詳細設計書.md S08に対応
    - 氏名：必須、最大100文字
    - 社員ID：任意、最大50文字、英数字コード形式、一意性チェックなし（会社発行の社員番号。
      内部主キーのemployee.idとは別項目。2026-06-23追加）
    - 性別：必須
    - 入居者区分：必須
    - 所属・事業部：任意、最大100文字
    - 赴任日：任意、日付形式（2026-06-23、「来日日」から改名）
    - 連絡先（電話）：任意、最大50文字、半角数字・ハイフンのみ
    - 連絡先（メール）：任意、最大100文字、メール形式
    - 初めて寮を使用した入寮日：表示専用。入居者区分を問わず表示する（2026-06-25修正、06_課題一覧.md
      No.0049。旧版は日本社員のみ表示・設定可能だったが、中国出張社員にも設定可能にすべきと
      ユーザーが判断したため変更。ただし長期利用者判定（S12）は引き続き日本社員のみが対象
      （02_業務ロジック詳細設計書.md 3.2節、本フィールド自体の適用範囲とは別の業務スコープ上の限定））

  編集時（isEdit）のみ、画面下部に当該入居者の入退寮履歴一覧（GET /api/occupancy-histories?employeeId=xxx）
  を表示する。中国出張社員は何度も入退寮を繰り返すケースが多いため、入居者区分を問わず全件表示する
  （2026-06-23、06_課題一覧.md No.25）。
-->
<template>
  <div class="form-page-card">
    <h3>{{ isEdit ? '入居者編集' : '入居者新規登録' }}</h3>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="180px"
      style="max-width: 600px"
    >
      <el-form-item label="氏名" prop="employeeName">
        <el-input v-model="form.employeeName" placeholder="氏名を入力" maxlength="100" show-word-limit />
      </el-form-item>

      <el-form-item label="社員ID" prop="employeeNo">
        <el-input v-model="form.employeeNo" placeholder="任意（会社発行の社員番号）" maxlength="50" show-word-limit />
      </el-form-item>

      <el-form-item label="性別" prop="gender">
        <el-radio-group v-model="form.gender">
          <el-radio :value="GENDER.MALE">男性</el-radio>
          <el-radio :value="GENDER.FEMALE">女性</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="入居者区分" prop="employeeType">
        <el-select v-model="form.employeeType" placeholder="選択してください" style="width: 200px">
          <el-option v-for="opt in EMPLOYEE_TYPE_OPTIONS" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
      </el-form-item>

      <el-form-item label="所属・事業部" prop="department">
        <el-input v-model="form.department" placeholder="任意" maxlength="100" show-word-limit />
      </el-form-item>

      <el-form-item label="赴任日" prop="arrivalDate">
        <el-date-picker
          v-model="form.arrivalDate"
          type="date"
          placeholder="日付を選択（任意）"
          value-format="YYYY-MM-DD"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item label="連絡先（電話）" prop="phone">
        <el-input v-model="form.phone" placeholder="任意、半角数字・ハイフンのみ" maxlength="50" />
      </el-form-item>

      <el-form-item label="連絡先（メール）" prop="email">
        <el-input v-model="form.email" placeholder="任意" maxlength="100" />
      </el-form-item>

      <!-- 表示専用項目：編集不可。入居者区分を問わず表示する（2026-06-25修正、06_課題一覧.md No.0049） -->
      <el-form-item label="初めて入寮日">
        <span class="readonly-field">{{ form.firstDormitoryDate || '未設定（入寮登録時に自動設定）' }}</span>
      </el-form-item>
    </el-form>

    <div class="form-actions">
      <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>

    <!-- 入退寮履歴一覧：中国出張社員等、何度も入退寮を繰り返す入居者の全履歴を表示する
         （2026-06-23、06_課題一覧.md No.25。入居者区分を問わず全件表示する） -->
    <div v-if="isEdit" class="history-area">
      <h4>入退寮履歴</h4>
      <el-table v-loading="historyLoading" :data="occupancyHistoryList" border stripe size="small">
        <el-table-column prop="dormitoryName" label="寮名称" min-width="120" />
        <el-table-column prop="roomName" label="部屋名称" min-width="120" />
        <el-table-column prop="moveInDate" label="入寮日" width="120" />
        <el-table-column label="退寮日" width="120">
          <template #default="{ row }">{{ row.moveOutDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="在寮状況" width="100">
          <template #default="{ row }">
            <el-tag :type="row.moveOutDate ? 'info' : 'success'">
              {{ row.moveOutDate ? '退寮済' : '在寮中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="退寮理由" min-width="140">
          <template #default="{ row }">{{ row.moveOutReason || '-' }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeDetailApi, createEmployeeApi, updateEmployeeApi } from '@/api/employee'
import { getOccupancyHistoryListApi } from '@/api/occupancyHistory'
import { GENDER, EMPLOYEE_TYPE, EMPLOYEE_TYPE_OPTIONS } from '@/utils/constants'
import { validatePhone, validateEmail } from '@/utils/validators'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  employeeName: '',
  employeeNo: '',
  gender: GENDER.MALE,
  employeeType: EMPLOYEE_TYPE.JAPANESE,
  department: '',
  arrivalDate: '',
  phone: '',
  email: '',
  // 表示専用項目。サーバーから返却された値をそのまま保持し、編集UIは持たせない
  firstDormitoryDate: ''
})

const rules = {
  employeeName: [
    { required: true, message: '氏名を入力してください', trigger: 'blur' },
    { max: 100, message: '100文字以内で入力してください', trigger: 'blur' }
  ],
  employeeNo: [{ max: 50, message: '50文字以内で入力してください', trigger: 'blur' }],
  gender: [{ required: true, message: '性別を選択してください', trigger: 'change' }],
  employeeType: [{ required: true, message: '入居者区分を選択してください', trigger: 'change' }],
  department: [{ max: 100, message: '100文字以内で入力してください', trigger: 'blur' }],
  phone: [
    { max: 50, message: '50文字以内で入力してください', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { max: 100, message: '100文字以内で入力してください', trigger: 'blur' },
    { validator: validateEmail, trigger: 'blur' }
  ]
}

async function fetchDetail() {
  const res = await getEmployeeDetailApi(route.params.id)
  Object.assign(form, res.data)
}

const occupancyHistoryList = ref([])
const historyLoading = ref(false)

/** 当該入居者の入退寮履歴を全件取得する（中国出張社員等の複数回入退寮に対応。06_課題一覧.md No.25） */
async function fetchOccupancyHistory() {
  historyLoading.value = true
  try {
    const res = await getOccupancyHistoryListApi({ page: 1, size: 1000, employeeId: route.params.id })
    occupancyHistoryList.value = res.data.list
  } finally {
    historyLoading.value = false
  }
}

/**
 * S09（入寮登録）の「新しい入居者を登録する」経由で遷移してきた場合（route.query.from===
 * 'occupancyCheckin'）、保存成功時はS09の同一入力状態（寮・部屋・入寮日）を引き継いだ上で
 * 新規登録した入居者を事前選択させるため、/occupancy-history/newへ戻る（2026-06-24、
 * 06_課題一覧.md No.0038）。
 */
function resolveOccupancyCheckinQuery() {
  return {
    dormitoryId: route.query.dormitoryId || undefined,
    roomId: route.query.roomId || undefined,
    moveInDate: route.query.moveInDate || undefined
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateEmployeeApi(route.params.id, form)
      ElMessage.success('更新しました')
      router.push('/employees')
    } else {
      const res = await createEmployeeApi(form)
      ElMessage.success('登録しました')
      if (route.query.from === 'occupancyCheckin') {
        router.push({
          path: '/occupancy-history/new',
          query: { employeeId: res.data, ...resolveOccupancyCheckinQuery() }
        })
      } else {
        router.push('/employees')
      }
    }
  } finally {
    submitting.value = false
  }
}

/** キャンセル：確認後、遷移元に応じて戻る（S09経由はS09へ、それ以外は入居者一覧へ） */
async function handleCancel() {
  try {
    await ElMessageBox.confirm('入力内容を破棄してよろしいですか？', '確認', {
      confirmButtonText: 'OK',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
  } catch {
    return
  }

  if (route.query.from === 'occupancyCheckin') {
    router.push({ path: '/occupancy-history/new', query: resolveOccupancyCheckinQuery() })
  } else {
    router.push('/employees')
  }
}

onMounted(() => {
  if (isEdit.value) {
    fetchDetail()
    fetchOccupancyHistory()
  }
})
</script>

<style scoped>
.readonly-field {
  color: #909399;
}

.history-area {
  margin-top: 24px;
  max-width: 900px;
}

.history-area h4 {
  margin-bottom: 12px;
}
</style>
