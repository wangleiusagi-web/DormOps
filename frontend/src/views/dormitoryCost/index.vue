<!--
  S23 寮コスト一覧画面（/dormitory-costs）
  対応API：GET /api/dormitory-costs（fromYearMonth／toYearMonth条件）、DELETE /api/dormitory-costs/{id}
  2026-06-24、06_課題一覧.md No.0048で新設。入居者から徴収する「寮費」（S14、rent_fee）とは別に、
  会社が賃貸契約に基づき実際に支払うコストを（寮＋対象年月）単位で管理する。
  「合計」列はrent+managementFee+electricityFee+waterFee+otherFeeの合計（バックエンドで算出済み）。

  2026-06-25、06_課題一覧.md No.0055・No.0056で変更：
  - 検索条件「寮」を削除（一覧で寮単位に絞り込む意味が薄いため。No.0055）。
  - 検索条件「対象年月」を単一選択からFrom／Toの範囲指定に変更し、初期値は両方とも当月（No.0056）。
-->
<template>
  <div>
    <!-- 区域1：検索エリア -->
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
          <el-button type="primary" :icon="Search" @click="handleSearch">検索</el-button>
          <el-button :icon="Refresh" @click="handleReset">リセット</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 区域2・3：一覧エリア＋操作エリア -->
    <div class="table-area">
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleCreate">新規登録</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border stripe :header-cell-style="LIST_TABLE_HEADER_STYLE">
        <el-table-column prop="dormitoryName" label="寮名称" min-width="120" />
        <el-table-column prop="targetYearMonth" label="対象年月" width="100" align="right" />
        <el-table-column label="家賃（円）" width="110" align="right">
          <template #default="{ row }">{{ formatAmount(row.rent) }}</template>
        </el-table-column>
        <el-table-column label="管理費（円）" width="110" align="right">
          <template #default="{ row }">{{ row.managementFee != null ? formatAmount(row.managementFee) : '-' }}</template>
        </el-table-column>
        <el-table-column label="電気費（円）" width="110" align="right">
          <template #default="{ row }">{{ row.electricityFee != null ? formatAmount(row.electricityFee) : '-' }}</template>
        </el-table-column>
        <el-table-column label="水道費（円）" width="110" align="right">
          <template #default="{ row }">{{ row.waterFee != null ? formatAmount(row.waterFee) : '-' }}</template>
        </el-table-column>
        <el-table-column label="その他（円）" width="110" align="right">
          <template #default="{ row }">{{ row.otherFee != null ? formatAmount(row.otherFee) : '-' }}</template>
        </el-table-column>
        <el-table-column label="合計（円）" width="120" align="right">
          <template #default="{ row }">{{ formatAmount(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">編集</el-button>
            <el-button type="danger" link @click="handleDelete(row)">削除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-area">
        <el-pagination
          v-model:current-page="pageQuery.page"
          v-model:page-size="pageQuery.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getDormitoryCostListApi, deleteDormitoryCostApi } from '@/api/dormitoryCost'
import { formatAmount } from '@/utils/format'
import { formatYearMonth } from '@/utils/date'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// 対象年月の初期値は当月〜当月（2026-06-25、06_課題一覧.md No.0056でFrom/To範囲指定に変更）
const currentYearMonth = formatYearMonth(new Date())

const searchForm = reactive({
  fromYearMonth: currentYearMonth,
  toYearMonth: currentYearMonth
})

const pageQuery = reactive({
  page: 1,
  size: 10
})

async function fetchList() {
  loading.value = true
  try {
    const res = await getDormitoryCostListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      fromYearMonth: searchForm.fromYearMonth || undefined,
      toYearMonth: searchForm.toYearMonth || undefined
    })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageQuery.page = 1
  fetchList()
}

function handleReset() {
  searchForm.fromYearMonth = currentYearMonth
  searchForm.toYearMonth = currentYearMonth
  handleSearch()
}

function handleCreate() {
  router.push('/dormitory-costs/new')
}

function handleEdit(row) {
  router.push(`/dormitory-costs/${row.id}/edit`)
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `「${row.dormitoryName}」${row.targetYearMonth}分の寮コストを削除します。よろしいですか？`,
      '確認',
      { confirmButtonText: 'OK', cancelButtonText: 'キャンセル', type: 'warning' }
    )
  } catch {
    return
  }

  await deleteDormitoryCostApi(row.id)
  ElMessage.success('削除しました')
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
