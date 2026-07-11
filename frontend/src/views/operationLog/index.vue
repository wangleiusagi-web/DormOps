<!--
  S22 操作ログ一覧画面（/operation-logs）
  対応API：GET /api/operation-logs（startDate／endDate条件、2026-06-23追加。yyyy-MM-dd、createdAtの範囲検索）
-->
<template>
  <div>
    <!-- 区域1：検索エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="操作種別">
          <el-select v-model="searchForm.operationType" placeholder="すべて" clearable style="width: 160px">
            <el-option label="すべて" value="" />
            <el-option
              v-for="opt in OPERATION_TYPE_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作日時">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="～"
            start-placeholder="開始日"
            end-placeholder="終了日"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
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
        <el-table-column prop="id" label="ログID" width="80" align="right" />
        <el-table-column label="操作種別" width="110">
          <template #default="{ row }">{{ getLabelByValue(OPERATION_TYPE_OPTIONS, row.operationType) }}</template>
        </el-table-column>
        <el-table-column label="対象データ" width="200">
          <template #default="{ row }">{{ row.targetTable }}（ID:{{ row.targetId }}）</template>
        </el-table-column>
        <el-table-column prop="operator" label="操作者" width="120" />
        <el-table-column prop="createdAt" label="操作日時" width="180" />
        <el-table-column prop="operationContent" label="操作内容" min-width="260" />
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
import { Search, Refresh } from '@element-plus/icons-vue'
import { getOperationLogListApi } from '@/api/operationLog'
import { OPERATION_TYPE_OPTIONS, getLabelByValue } from '@/utils/constants'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dateRange = ref([])

const searchForm = reactive({
  operationType: ''
})

const pageQuery = reactive({
  page: 1,
  size: 20
})

async function fetchList() {
  loading.value = true
  try {
    const [startDate, endDate] = dateRange.value && dateRange.value.length === 2 ? dateRange.value : [undefined, undefined]
    const res = await getOperationLogListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      operationType: searchForm.operationType === '' ? undefined : searchForm.operationType,
      startDate,
      endDate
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
  searchForm.operationType = ''
  dateRange.value = []
  handleSearch()
}

onMounted(() => {
  fetchList()
})
</script>
