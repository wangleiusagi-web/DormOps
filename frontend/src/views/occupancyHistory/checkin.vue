<!--
  S09 入退寮処理画面（入寮登録、/occupancy-history/new）
  対応API：POST /api/occupancy-histories
  バリデーション：04_画面詳細設計書.md S09に対応
    - 入居者：必須選択
    - 寮：必須選択
    - 部屋：必須選択、入居者の性別と寮種別が不一致の部屋はグレーアウト（一次防御。最終検証はサーバー側）
    - 入寮日：必須、日付形式、未来日付も許可
    - サーバー側エラー：性別不一致のエラーメッセージをそのまま表示

  「部屋」セレクトボックスは選択中の寮の全部屋を表示する（2026-06-23、06_課題一覧.md No.20で
  GET /api/rooms/vacancies（空き部屋限定）からGET /api/rooms（全部屋、status＝VACANT/OCCUPIED/
  OVERCAPACITY）に変更。No.27で部屋の定員は強制制約ではなくなったため、入居中・定員超過の部屋も
  選択可能にする。グレーアウトは性別と寮種別の不一致のみで行う）。

  画面遷移：S13（空き室一覧）から「この部屋に入寮登録する」リンク経由で遷移した場合、
  クエリパラメータ dormitoryId・roomId を受け取り、寮・部屋を事前選択した状態で表示する
  （2026-06-23、06_課題一覧.md No.8で修正。以前はroomIdのみを受け取り寮名称の一致で寮を
  検索する実装だったが、fetchDormitoryOptions()がform.dormitoryId未設定時にfetchRoomOptions()を
  呼ばないためroomOptionsが常に空となり、事前選択が一度も成立しなかった。S13側でdormitoryIdも
  直接渡す方式に変更し、名称一致による再検索を廃止した）。

  入居者数が多い場合に備え、「入居者」セレクトボックスは全件事前ロードではなく、
  入力文字に応じて GET /api/employees?employeeName=xxx（最大20件）を都度呼び出す
  remote検索方式とする（2026-06-23、06_課題一覧.md No.4で確定）。
  「寮」セレクトボックスは、選択中の入居者の性別に対応する寮種別のみに絞り込む
  （同No.4で確定。部屋レベルの性別グレーアウトと合わせ、寮レベルでも不適合な選択肢を出さない）。

  画面遷移：S07（入居者一覧）の「入寮」ボタン経由で遷移した場合、クエリパラメータemployeeIdを
  受け取り、入居者を事前選択した状態で表示する（2026-06-23、06_課題一覧.md No.32）。remote検索方式
  のため、対象1件のみをemployeeOptionsに詰めてから事前選択する。

  画面遷移（2026-06-24、06_課題一覧.md No.0038で確定）：遷移元をクエリパラメータfromで区別する。
  S07経由＝from=employeeList、S13経由＝from=vacancyList、サイドメニューから直接遷移時はfrom未指定。
  「入寮登録」ボタン押下成功時・「キャンセル」確認「はい」後の遷移先は、いずれもfromに応じて
  employeeList→/employees、vacancyList→/vacancy、未指定→/occupancy-history（成功時）または
  画面遷移せず入力値クリアのみ（キャンセル時）に分岐する。
  「新しい入居者を登録する」リンクはfrom=occupancyCheckinに加え、離脱前に入力済みだった
  dormitoryId・roomId・moveInDateもクエリで渡し、S08（入居者新規登録）往復後も復元する。

  「初めて入寮日」の案内表示は入居者区分を問わず表示する（2026-06-25修正、06_課題一覧.md No.0049。
  旧版は日本社員のみだったが、中国出張社員にも初回入寮日を設定可能にすべきとユーザーが判断したため変更）。
-->
<template>
  <div class="form-page-card">
    <h3>入寮登録</h3>

    <el-form ref="formRef" :model="form" :rules="rules" label-width="160px" style="max-width: 600px">
      <!-- 区域1：入居者選択エリア -->
      <el-form-item label="入居者" prop="employeeId">
        <el-select
          v-model="form.employeeId"
          placeholder="氏名を入力して検索"
          filterable
          remote
          reserve-keyword
          :remote-method="searchEmployees"
          :loading="employeeSearchLoading"
          style="width: 320px"
          @change="handleEmployeeChange"
        >
          <el-option
            v-for="emp in employeeOptions"
            :key="emp.id"
            :label="`${emp.employeeName}（${getLabelByValue(GENDER_OPTIONS, emp.gender)}）`"
            :value="emp.id"
          />
        </el-select>
        <el-button type="primary" link @click="handleCreateEmployee">
          新しい入居者を登録する
        </el-button>
      </el-form-item>

      <!-- 区域2：入居先選択エリア -->
      <el-form-item label="寮" prop="dormitoryId">
        <el-select
          v-model="form.dormitoryId"
          placeholder="寮を選択"
          style="width: 320px"
          @change="handleDormitoryChange"
        >
          <el-option
            v-for="dorm in filteredDormitoryOptions"
            :key="dorm.id"
            :label="dorm.dormitoryName"
            :value="dorm.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="部屋" prop="roomId">
        <el-select v-model="form.roomId" placeholder="部屋を選択" style="width: 320px">
          <el-option
            v-for="room in roomOptions"
            :key="room.id"
            :label="`${room.roomName}（${ROOM_STATUS_LABEL[room.status]}）`"
            :value="room.id"
            :disabled="!isRoomSelectable()"
          />
        </el-select>
      </el-form-item>

      <!-- 区域3：期間入力エリア -->
      <el-form-item label="入寮日" prop="moveInDate">
        <el-date-picker
          v-model="form.moveInDate"
          type="date"
          placeholder="入寮日を選択"
          value-format="YYYY-MM-DD"
          style="width: 220px"
        />
      </el-form-item>

      <el-form-item v-if="showFirstDormitoryHint" label="初めて入寮日">
        <span class="readonly-field">{{ firstDormitoryHintText }}</span>
      </el-form-item>

      <!-- 区域4：検証メッセージエリア -->
      <el-alert
        v-if="errorMessage"
        :title="errorMessage"
        type="error"
        show-icon
        :closable="false"
        style="margin-bottom: 16px"
      />
    </el-form>

    <!-- 区域5：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" :loading="submitting" @click="handleSubmit">入寮登録</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeListApi, getEmployeeDetailApi } from '@/api/employee'
import { getDormitoryListApi } from '@/api/dormitory'
import { getRoomListApi } from '@/api/room'
import { createOccupancyHistoryApi } from '@/api/occupancyHistory'
import { GENDER, GENDER_OPTIONS, DORMITORY_TYPE, ROOM_STATUS_LABEL } from '@/utils/constants'
import { getLabelByValue } from '@/utils/constants'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const errorMessage = ref('')

const employeeOptions = ref([])
const employeeSearchLoading = ref(false)
const dormitoryOptions = ref([])
const roomOptions = ref([])

const selectedEmployee = ref(null)

const form = reactive({
  employeeId: route.query.employeeId ? Number(route.query.employeeId) : null,
  dormitoryId: route.query.dormitoryId ? Number(route.query.dormitoryId) : null,
  roomId: route.query.roomId ? Number(route.query.roomId) : null,
  moveInDate: route.query.moveInDate || ''
})

const rules = {
  employeeId: [{ required: true, message: '入居者を選択してください', trigger: 'change' }],
  dormitoryId: [{ required: true, message: '寮を選択してください', trigger: 'change' }],
  roomId: [{ required: true, message: '部屋を選択してください', trigger: 'change' }],
  moveInDate: [{ required: true, message: '入寮日を入力してください', trigger: 'change' }]
}

// 「初めて寮を使用した入寮日」の案内文を表示する（2026-06-25修正、入居者区分を問わず表示）
const showFirstDormitoryHint = computed(() => !!selectedEmployee.value)

const firstDormitoryHintText = computed(() => {
  const emp = selectedEmployee.value
  if (!emp) return ''
  return emp.firstDormitoryDate
    ? emp.firstDormitoryDate
    : '今回の入寮日が初回値として設定されます'
})

/** 入居者をremote検索する（全件事前ロードはせず、入力文字に応じて最大20件を取得する） */
async function searchEmployees(query) {
  if (!query) {
    employeeOptions.value = []
    return
  }
  employeeSearchLoading.value = true
  try {
    const res = await getEmployeeListApi({ page: 1, size: 20, employeeName: query })
    employeeOptions.value = res.data.list
  } finally {
    employeeSearchLoading.value = false
  }
}

/** S07からemployeeIdを受け取っている場合、対象1件をemployeeOptionsに詰めて事前選択する */
async function fetchPreselectedEmployee() {
  if (!form.employeeId) return
  const res = await getEmployeeDetailApi(form.employeeId)
  employeeOptions.value = [res.data]
  selectedEmployee.value = res.data
}

/** 寮一覧を取得する */
async function fetchDormitoryOptions() {
  const res = await getDormitoryListApi({ page: 1, size: 1000 })
  dormitoryOptions.value = res.data.list
  if (form.dormitoryId) {
    await fetchRoomOptions()
  }
}

/** 選択中の寮の全部屋を取得する（定員は強制制約ではないため、入居中・定員超過の部屋も含めて表示する。No.20・No.27） */
async function fetchRoomOptions() {
  if (!form.dormitoryId) {
    roomOptions.value = []
    return
  }
  const res = await getRoomListApi({ dormitoryId: form.dormitoryId, page: 1, size: 1000 })
  roomOptions.value = res.data.list
}

// 選択中入居者の性別に対応する寮種別（未選択時はnull）
const expectedDormitoryType = computed(() => {
  if (!selectedEmployee.value) return null
  return selectedEmployee.value.gender === GENDER.MALE ? DORMITORY_TYPE.MALE : DORMITORY_TYPE.FEMALE
})

// 「寮」セレクトボックスの選択肢：入居者未選択時は全件、選択時は性別に対応する寮種別のみ
const filteredDormitoryOptions = computed(() => {
  if (expectedDormitoryType.value === null) return dormitoryOptions.value
  return dormitoryOptions.value.filter((dorm) => dorm.dormitoryType === expectedDormitoryType.value)
})

// 選択中の寮の種別（RoomVOには寮種別が無いため、寮一覧から逆引きする。roomOptionsの全件は同一寮に属する）
const selectedDormitoryType = computed(() => {
  const dorm = dormitoryOptions.value.find((d) => d.id === form.dormitoryId)
  return dorm ? dorm.dormitoryType : null
})

/** 入居者選択時：選択中入居者の情報を保持し、性別と矛盾する寮・部屋の選択をクリアする */
function handleEmployeeChange(employeeId) {
  selectedEmployee.value = employeeOptions.value.find((emp) => emp.id === employeeId) || null

  if (form.dormitoryId && !filteredDormitoryOptions.value.some((dorm) => dorm.id === form.dormitoryId)) {
    form.dormitoryId = null
    form.roomId = null
    roomOptions.value = []
  }
}

/** 寮選択時：部屋一覧を再取得し、選択済み部屋をクリアする */
async function handleDormitoryChange() {
  form.roomId = null
  await fetchRoomOptions()
}

/**
 * 部屋が選択可能か判定する（入居者の性別と寮種別の整合チェック、一次防御。最終検証はサーバー側）。
 * 部屋の定員は強制制約ではないため、入居中・定員超過であることを理由に選択不可にはしない（No.27）。
 */
function isRoomSelectable() {
  if (!selectedEmployee.value) return true
  return selectedDormitoryType.value === expectedDormitoryType.value
}

/** 遷移元（route.query.from）に応じた一覧画面の戻り先パスを返す。未指定（サイドメニュー直接遷移）はnull */
function resolveListPathByFrom() {
  if (route.query.from === 'employeeList') return '/employees'
  if (route.query.from === 'vacancyList') return '/vacancy'
  return null
}

/** 入寮登録処理 */
async function handleSubmit() {
  errorMessage.value = ''
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createOccupancyHistoryApi({
      employeeId: form.employeeId,
      roomId: form.roomId,
      moveInDate: form.moveInDate
    })
    ElMessage.success('入寮登録が完了しました')
    router.push(resolveListPathByFrom() || '/occupancy-history')
  } catch (err) {
    // サーバー側の業務エラー（同一社員の期間重複・性別不一致等）をそのまま検証メッセージエリアに表示する
    errorMessage.value = err.message || '入寮登録に失敗しました'
  } finally {
    submitting.value = false
  }
}

/**
 * キャンセル：確認後、遷移元の画面に戻る。サイドメニューから直接遷移してきた場合（from未指定）は
 * 戻り先が定まらないため、画面遷移せず入力値をクリアするのみとする（2026-06-24、06_課題一覧.md No.0038）。
 */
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

  const listPath = resolveListPathByFrom()
  if (listPath) {
    router.push(listPath)
    return
  }

  form.employeeId = null
  form.dormitoryId = null
  form.roomId = null
  form.moveInDate = ''
  selectedEmployee.value = null
  roomOptions.value = []
  errorMessage.value = ''
}

/** 「新しい入居者を登録する」：現在の入力内容（寮・部屋・入寮日）を引き継いでS08へ遷移する */
function handleCreateEmployee() {
  router.push({
    path: '/employees/new',
    query: {
      from: 'occupancyCheckin',
      dormitoryId: form.dormitoryId || undefined,
      roomId: form.roomId || undefined,
      moveInDate: form.moveInDate || undefined
    }
  })
}

onMounted(async () => {
  // S13からdormitoryId・roomIdを受け取っている場合、fetchDormitoryOptions()内で
  // form.dormitoryIdが既にtruthyなため、寮一覧取得に続けてfetchRoomOptions()が呼ばれ、
  // 部屋一覧（roomOptions）にform.roomIdに対応する部屋が含まれた状態になる。
  // S07からemployeeIdを受け取っている場合は、selectedEmployeeを先に確定させることで
  // 寮セレクトボックスの性別フィルタ（filteredDormitoryOptions）が初回表示から正しく働く。
  await Promise.all([fetchPreselectedEmployee(), fetchDormitoryOptions()])
})
</script>

<style scoped>
.readonly-field {
  color: #909399;
}
</style>
