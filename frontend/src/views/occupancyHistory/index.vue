<!--
  S10 入居履歴一覧画面（/occupancy-history）
  対応API：GET /api/occupancy-histories（status条件、2026-06-23追加：0=在寮中、1=退寮済、省略時は全件）
  「在寮状況」列はmoveOutDateの有無から判定する（バックエンドAPIの追加呼び出しは不要）。
  タグ色分け：在寮中（moveOutDateがnull）→緑、退寮済（moveOutDateあり）→グレー。
-->
<template>
  <div>
    <!-- 区域1：検索エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="寮">
          <el-select v-model="searchForm.dormitoryId" placeholder="すべて" clearable style="width: 180px">
            <el-option label="すべて" value="" />
            <el-option
              v-for="dorm in dormitoryOptions"
              :key="dorm.id"
              :label="dorm.dormitoryName"
              :value="dorm.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="在寮状況">
          <el-select v-model="searchForm.status" placeholder="すべて" clearable style="width: 140px">
            <el-option label="すべて" value="" />
            <el-option label="在寮中" :value="0" />
            <el-option label="退寮済" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">検索</el-button>
          <el-button :icon="Refresh" @click="handleReset">リセット</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 区域2：一覧エリア -->
    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" border stripe :header-cell-style="LIST_TABLE_HEADER_STYLE">
        <el-table-column prop="id" label="入居履歴ID" width="100" align="right" />
        <el-table-column prop="employeeName" label="社員氏名" min-width="120" />
        <el-table-column prop="dormitoryName" label="寮名称" min-width="120" />
        <el-table-column prop="roomName" label="部屋名称" min-width="120" />
        <el-table-column prop="moveInDate" label="入寮日" width="120" />
        <el-table-column label="在寮状況" width="100">
          <template #default="{ row }">
            <el-tag :type="row.moveOutDate ? 'info' : 'success'">
              {{ row.moveOutDate ? '退寮済' : '在寮中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="退寮日" width="120">
          <template #default="{ row }">{{ row.moveOutDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="退寮理由" min-width="140">
          <template #default="{ row }">{{ row.moveOutReason || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.moveOutDate" type="primary" link @click="handleCheckout(row)">
              退寮処理
            </el-button>
            <span v-else>-</span>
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
import { Search, Refresh } from '@element-plus/icons-vue'
import { getOccupancyHistoryListApi } from '@/api/occupancyHistory'
import { getDormitoryListApi } from '@/api/dormitory'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dormitoryOptions = ref([])

const searchForm = reactive({
  dormitoryId: '',
  status: ''
})

const pageQuery = reactive({
  page: 1,
  size: 10
})

async function fetchDormitoryOptions() {
  const res = await getDormitoryListApi({ page: 1, size: 1000 })
  dormitoryOptions.value = res.data.list
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getOccupancyHistoryListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      dormitoryId: searchForm.dormitoryId || undefined,
      status: searchForm.status === '' ? undefined : searchForm.status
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
  searchForm.dormitoryId = ''
  searchForm.status = ''
  handleSearch()
}

function handleCheckout(row) {
  router.push(`/occupancy-history/${row.id}/checkout`)
}

onMounted(() => {
  fetchDormitoryOptions()
  fetchList()
})
</script>
