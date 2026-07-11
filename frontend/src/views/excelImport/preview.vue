<!--
  S21 Excel取込画面（プレビュー・確定、/excel-import/preview?batchId=xxx）
  対応API：GET /api/excel-imports/{batchId}/preview, POST /api/excel-imports/{batchId}/confirm
  バリデーション：04_画面詳細設計書.md S21に対応
    - 寮種別セレクトボックス（各ブロック）：検出した全ブロックで未設定の場合は確定不可
    - 在寮中として扱うチェックボックス（E002退寮日行）：未チェックの場合は確定不可
    - プレビュー件数が0件の場合は確定不可

  Excelには寮種別・性別を表す列が存在しないため（05_Excel取込詳細仕様書.md 2章・6章参照）、
  本画面で寮種別を個別設定する。確定処理時、employee.genderは設定された寮種別の値をそのまま
  サーバー側で導出するため、本画面では性別の個別入力は不要。

  入居者区分（5値：日本社員／CDXT／瀋陽／大連／その他）は所属列の値から必ずいずれかに自動解決される
  ため（2026-06-25、06_課題一覧.md No.0051。「その他」が受け皿のため旧E005のような未解決状態は無い）、
  本画面での個別選択は不要。
-->
<template>
  <div class="table-area preview-page" v-loading="loading">
    <h3>Excel取込（プレビュー・確定）</h3>
    <p class="preview-summary">寮{{ blocks.length }}件、部屋{{ totalRoomCount }}件が検出されました。</p>

    <el-card v-for="block in blocks" :key="block.blockIndex" class="block-card" shadow="never">
      <template #header>
        <div class="block-header">
          <div class="block-info">
            <span class="block-name">{{ block.dormitoryName }}</span>
            <span class="block-address">{{ block.address }}</span>
          </div>
          <div class="dormitory-type-item">
            <span class="dormitory-type-label">寮種別</span>
            <el-select v-model="dormitoryTypeMap[block.blockIndex]" placeholder="未設定" style="width: 160px">
              <el-option v-for="opt in DORMITORY_TYPE_OPTIONS" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="block.rooms" border :header-cell-style="headerStyle">
        <el-table-column prop="roomName" label="部屋詳細" width="110" />
        <el-table-column label="エアコン" width="90" align="center">
          <template #default="{ row }">{{ row.hasAircon ? '有' : '無' }}</template>
        </el-table-column>
        <el-table-column label="日額基準料金" width="120" align="right">
          <template #default="{ row }">{{ formatAmount(row.dailyBaseRent) }}</template>
        </el-table-column>
        <el-table-column label="氏名" width="110">
          <template #default="{ row }">{{ row.isVacant ? '空室' : row.employeeName }}</template>
        </el-table-column>
        <el-table-column label="入居者区分" width="180">
          <template #default="{ row }">
            <span v-if="row.isVacant">－</span>
            <span v-else>{{ getLabelByValue(EMPLOYEE_TYPE_OPTIONS, row.employeeType) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="事業部" width="100" />
        <el-table-column label="入寮日" width="110">
          <template #default="{ row }">{{ row.moveInDate || '－' }}</template>
        </el-table-column>
        <el-table-column label="退寮日" width="220">
          <template #default="{ row }">
            <template v-if="row.moveOutDateRaw">
              <div class="move-out-raw">入力値：「{{ row.moveOutDateRaw }}」</div>
              <el-checkbox v-model="moveOutNullDecisionMap[row.excelRowNumber]">在寮中として扱う</el-checkbox>
            </template>
            <span v-else>{{ row.moveOutDate || '在寮中' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="初めて入寮日" width="140">
          <template #default="{ row }">{{ row.firstDormitoryDate || '－' }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 区域2：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" :loading="confirming" @click="handleConfirm">取込を確定する</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getExcelImportPreviewApi, confirmExcelImportApi } from '@/api/excelImport'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'
import { formatAmount } from '@/utils/format'
import { DORMITORY_TYPE_OPTIONS, EMPLOYEE_TYPE_OPTIONS, getLabelByValue } from '@/utils/constants'

const route = useRoute()
const router = useRouter()
const batchId = route.query.batchId

const headerStyle = () => LIST_TABLE_HEADER_STYLE
const loading = ref(false)
const confirming = ref(false)
const blocks = ref([])

const dormitoryTypeMap = reactive({})
const moveOutNullDecisionMap = reactive({})

const totalRoomCount = computed(() => blocks.value.reduce((sum, b) => sum + b.rooms.length, 0))

async function fetchPreview() {
  if (!batchId) {
    ElMessage.warning('アップロード情報が見つかりません。S18からやり直してください')
    router.push('/excel-import/upload')
    return
  }
  loading.value = true
  try {
    const res = await getExcelImportPreviewApi(batchId)
    blocks.value = res.data.list
  } finally {
    loading.value = false
  }
}

function validateBeforeConfirm() {
  if (totalRoomCount.value === 0) {
    ElMessage.warning('取込対象データがありません')
    return false
  }
  for (const block of blocks.value) {
    if (!dormitoryTypeMap[block.blockIndex]) {
      ElMessage.warning(`「${block.dormitoryName}」の寮種別が未設定です`)
      return false
    }
    for (const room of block.rooms) {
      if (room.moveOutDateRaw && !moveOutNullDecisionMap[room.excelRowNumber]) {
        ElMessage.warning(`行${room.excelRowNumber}の退寮日が未解決です`)
        return false
      }
    }
  }
  return true
}

async function handleConfirm() {
  if (!validateBeforeConfirm()) return

  const dormitoryTypeAssignments = blocks.value.map((b) => ({
    blockIndex: b.blockIndex,
    dormitoryType: dormitoryTypeMap[b.blockIndex]
  }))
  const moveOutNullDecisions = Object.entries(moveOutNullDecisionMap)
    .filter(([, v]) => v)
    .map(([k]) => ({ excelRowNumber: Number(k), treatAsStillResiding: true }))

  confirming.value = true
  try {
    const res = await confirmExcelImportApi(batchId, {
      dormitoryTypeAssignments,
      moveOutNullDecisions
    })
    const result = res.data
    ElMessage.success(
      `取込が完了しました（寮${result.dormitoryCount}件、部屋${result.roomCount}件、` +
        `入居者${result.employeeCount}件、入居履歴${result.occupancyHistoryCount}件）`
    )
    router.push('/dormitories')
  } finally {
    confirming.value = false
  }
}

function handleCancel() {
  router.push('/menu')
}

onMounted(() => {
  fetchPreview()
})
</script>

<style scoped>
.preview-page {
  max-width: none;
}

.preview-summary {
  color: #606266;
  margin-bottom: 16px;
}

.block-card {
  margin-bottom: 20px;
}

.block-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.block-info {
  display: flex;
  flex-direction: column;
}

.block-name {
  font-weight: 700;
  font-size: 15px;
}

.block-address {
  color: #909399;
  font-size: 13px;
}

.dormitory-type-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.dormitory-type-label {
  font-size: 14px;
  color: #606266;
}

.move-out-raw {
  color: #e6a23c;
  font-size: 12px;
  margin-bottom: 4px;
}
</style>
