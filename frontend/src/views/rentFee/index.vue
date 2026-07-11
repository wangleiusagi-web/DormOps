<!--
  S14 寮費一覧・確定画面（/rent-fees）
  対応API：GET /api/rent-fees（fromYearMonth／toYearMonth条件）、POST /api/rent-fees/calculate、
           PUT /api/rent-fees/confirm、PUT /api/rent-fees/{id}/unlock
  バリデーション：04_画面詳細設計書.md S14に対応
    - 対象年月（一覧検索用、From～To）：必須、yyyy-MM形式
    - 算定対象年月（算定実行用、単一月。一覧の検索条件とは独立）：必須、yyyy-MM形式
    - 確定対象チェック：1件以上選択必須（「選択した行を確定する」押下時）
    - 算定実行時、既に確定済（status=1）の対象はスキップしメッセージで件数を通知
    - 確定解除：確定済（status=1）の行にのみ表示。確認ダイアログを表示してから実行
      （対応API: PUT /api/rent-fees/{id}/unlock。行単位のAPIのためテーブルの操作列に配置する）
  画面初期表示時は当月を対象年月（From・To）・算定対象年月の初期値とし、自動的に一覧を取得する
  （他の一覧画面と同様の挙動）。

  2026-06-25、06_課題一覧.md No.0059〜No.0061で変更：
  - 対象年月（一覧検索用）を単一選択からFrom／Toの範囲指定に変更（No.0059）。算定実行は元々
    `RentFeeCalculateDTO`という別DTOで単一の対象年月を取るため、バックエンドの算定ロジックへの
    影響はなく、フロントエンドの算定実行用の月選択（算定対象年月）を一覧検索条件と分離した。
  - 一覧データが多い場合にページ全体がスクロールしてしまう問題を解消するため、テーブルに
    `max-height="600"`を指定し、ヘッダー固定で本文のみが内部スクロールする形式に変更（No.0060）。
  - 表頭文字の表示不全・折返しを解消するため列幅を調整：社員氏名100→80、寮名称・部屋名称160→128、
    算出金額（円）120→138、確定ステータス110→126（算出根拠・操作は変更なし）（No.0061）。
-->
<template>
  <div>
    <!-- 区域1：対象年月選択エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="対象年月">
          <el-date-picker
            v-model="searchForm.fromYearMonth"
            type="month"
            placeholder="開始月"
            value-format="YYYY-MM"
            style="width: 140px"
          />
          <span class="range-separator">～</span>
          <el-date-picker
            v-model="searchForm.toYearMonth"
            type="month"
            placeholder="終了月"
            value-format="YYYY-MM"
            style="width: 140px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">表示</el-button>
        </el-form-item>
        <el-form-item label="算定対象年月">
          <el-date-picker
            v-model="calculateYearMonth"
            type="month"
            placeholder="算定対象年月を選択"
            value-format="YYYY-MM"
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" :loading="calculating" @click="handleCalculate">算定実行</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 区域2・3：一覧エリア＋アクションエリア -->
    <div class="table-area">
      <div class="table-toolbar">
        <el-button type="primary" :disabled="selectedRows.length === 0" @click="handleConfirm">
          選択した行を確定する
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        max-height="600"
        :header-cell-style="LIST_TABLE_HEADER_STYLE"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" :selectable="isRowSelectable" />
        <el-table-column prop="employeeName" label="社員氏名" min-width="80" />
        <el-table-column label="寮名称・部屋名称" min-width="128">
          <template #default="{ row }">{{ row.dormitoryName }} / {{ row.roomName }}</template>
        </el-table-column>
        <el-table-column label="算出金額（円）" width="138" align="right">
          <template #default="{ row }">{{ formatAmount(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="calculationBasis" label="算出根拠" min-width="220">
          <template #default="{ row }">{{ row.calculationBasis || '-' }}</template>
        </el-table-column>
        <el-table-column label="確定ステータス" width="126">
          <template #default="{ row }">
            <el-tag :type="RENT_FEE_STATUS_TAG_TYPE[row.status]">
              {{ RENT_FEE_STATUS_LABEL[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === RENT_FEE_STATUS.CONFIRMED"
              type="warning"
              link
              @click="handleUnlock(row)"
            >
              確定を解除する
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getRentFeeListApi,
  calculateRentFeesApi,
  confirmRentFeesApi,
  unlockRentFeeApi
} from '@/api/rentFee'
import { RENT_FEE_STATUS, RENT_FEE_STATUS_LABEL, RENT_FEE_STATUS_TAG_TYPE } from '@/utils/constants'
import { formatAmount } from '@/utils/format'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const loading = ref(false)
const calculating = ref(false)
const tableData = ref([])
const selectedRows = ref([])

/** 対象年月の初期値は当月（yyyy-MM） */
function getCurrentYearMonth() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

// 一覧の検索条件（対象年月From～To、初期値はいずれも当月。2026-06-25、06_課題一覧.md No.0059）
const searchForm = reactive({
  fromYearMonth: getCurrentYearMonth(),
  toYearMonth: getCurrentYearMonth()
})

// 算定実行の対象年月（一覧の検索条件とは独立。算定は常に単一の月に対して行うため。No.0059）
const calculateYearMonth = ref(getCurrentYearMonth())

async function fetchList() {
  loading.value = true
  try {
    const res = await getRentFeeListApi({
      fromYearMonth: searchForm.fromYearMonth || undefined,
      toYearMonth: searchForm.toYearMonth || undefined
    })
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  fetchList()
}

/** 確定済み（status=1）の行は選択不可（再確定の無効操作を防止） */
function isRowSelectable(row) {
  return row.status !== RENT_FEE_STATUS.CONFIRMED
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

/** 算定実行：算定対象年月の寮費を一括算定する */
async function handleCalculate() {
  if (!calculateYearMonth.value) {
    ElMessage.warning('算定対象年月を選択してください')
    return
  }

  calculating.value = true
  try {
    const res = await calculateRentFeesApi({ targetYearMonth: calculateYearMonth.value })
    ElMessage.success(res.msg)
    fetchList()
  } finally {
    calculating.value = false
  }
}

/** 選択した行を確定する */
async function handleConfirm() {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('確定する行を選択してください')
    return
  }

  try {
    await ElMessageBox.confirm(
      `選択した${selectedRows.value.length}件を確定します。よろしいですか？`,
      '確認',
      { confirmButtonText: 'OK', cancelButtonText: 'キャンセル', type: 'warning' }
    )
  } catch {
    return
  }

  const res = await confirmRentFeesApi({ rentFeeIds: selectedRows.value.map((row) => row.id) })
  ElMessage.success(res.msg)
  fetchList()
}

/** 確定を解除する（行単位） */
async function handleUnlock(row) {
  try {
    await ElMessageBox.confirm('確定を解除しますか？再算定が可能になります', '確認', {
      confirmButtonText: 'OK',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
  } catch {
    return
  }

  await unlockRentFeeApi(row.id)
  ElMessage.success('確定を解除しました')
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.range-separator {
  margin: 0 8px;
}
</style>
