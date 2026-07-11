<!--
  S03 寮一覧画面（/dormitories）
  対応API：GET /api/dormitories、DELETE /api/dormitories/{id}
  構成：検索エリア＋データテーブル（行内操作）＋ページネーション＋新規登録ボタン
  一覧のID列は主キーをそのまま表示し、連番（No.）列は持たない（2026-06-23、06_課題一覧.md No.2で確定。
  全一覧画面で統一）。
-->
<template>
  <div>
    <!-- 区域1：検索エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="寮名称">
          <el-input
            v-model="searchForm.dormitoryName"
            placeholder="寮名称を入力（部分一致）"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="寮種別">
          <el-select v-model="searchForm.dormitoryType" placeholder="すべて" clearable style="width: 160px">
            <el-option label="すべて" value="" />
            <el-option
              v-for="opt in DORMITORY_TYPE_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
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
        <el-table-column label="寮ID" width="80" align="right">
          <template #default="{ row }">{{ formatDormitoryId(row.id) }}</template>
        </el-table-column>
        <el-table-column prop="dormitoryName" label="寮名称" min-width="140" />
        <el-table-column prop="address" label="住所" min-width="220" />
        <el-table-column prop="layout" label="間取り" width="100">
          <template #default="{ row }">{{ row.layout || '-' }}</template>
        </el-table-column>
        <el-table-column label="寮種別" width="100">
          <template #default="{ row }">
            {{ getLabelByValue(DORMITORY_TYPE_OPTIONS, row.dormitoryType) }}
          </template>
        </el-table-column>
        <el-table-column prop="roomCount" label="部屋数" width="80" align="right" />
        <el-table-column prop="totalCapacity" label="定員" width="80" align="right" />
        <el-table-column prop="occupantCount" label="入居人数" width="90" align="right" />
        <el-table-column label="入居率" min-width="160">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min(row.occupancyRate, 100)"
              :color="occupancyProgressColor(row)"
              :format="() => `${row.occupancyRate}%`"
              :stroke-width="14"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewRooms(row)">部屋一覧</el-button>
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
import { getDormitoryListApi, deleteDormitoryApi } from '@/api/dormitory'
import { DORMITORY_TYPE_OPTIONS, getLabelByValue } from '@/utils/constants'
import { formatDormitoryId } from '@/utils/format'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const searchForm = reactive({
  dormitoryName: '',
  dormitoryType: ''
})

const pageQuery = reactive({
  page: 1,
  size: 10
})

/** 一覧データ取得 */
async function fetchList() {
  loading.value = true
  try {
    const res = await getDormitoryListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      dormitoryName: searchForm.dormitoryName || undefined,
      dormitoryType: searchForm.dormitoryType || undefined
    })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 検索ボタン押下：1ページ目から再検索する */
function handleSearch() {
  pageQuery.page = 1
  fetchList()
}

/** リセットボタン押下：検索条件をクリアして再検索する */
function handleReset() {
  searchForm.dormitoryName = ''
  searchForm.dormitoryType = ''
  handleSearch()
}

/** 新規登録：S04（新規）へ遷移 */
function handleCreate() {
  router.push('/dormitories/new')
}

/** 編集：S04（編集）へ遷移 */
function handleEdit(row) {
  router.push(`/dormitories/${row.id}/edit`)
}

/** 部屋一覧：S05へ遷移 */
function handleViewRooms(row) {
  router.push(`/dormitories/${row.id}/rooms`)
}

/**
 * 入居率プログレスバーの色を入居人数・定員の関係から判定する（No.0041の4区分の考え方を流用）。
 * 0人→success（緑）、0<入居人数<定員→primary（青）、入居人数=定員→warning（橙）、
 * 入居人数>定員→danger（赤）。定員は強制制約ではないため超員（>100%）もあり得る。
 */
function occupancyProgressColor(row) {
  if (row.occupantCount === 0) return '#67c23a'
  if (row.occupantCount < row.totalCapacity) return '#409eff'
  if (row.occupantCount === row.totalCapacity) return '#e6a23c'
  return '#f56c6c'
}

/** 論理削除：確認ダイアログ→API呼び出し→再検索 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `寮「${row.dormitoryName}」を削除します。よろしいですか？`,
      '確認',
      { confirmButtonText: 'OK', cancelButtonText: 'キャンセル', type: 'warning' }
    )
  } catch {
    return
  }

  await deleteDormitoryApi(row.id)
  ElMessage.success('削除しました')
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>
