<!--
  S12 長期利用者一覧画面（/long-term-residents）
  対応API：GET /api/occupancy-histories/long-term-residents
  バリデーション：04_画面詳細設計書.md S12に対応
    - 基準年数：必須、整数、1以上、デフォルト3
  通算利用期間が基準年数を超える行は警告色（背景強調）で表示する。
-->
<template>
  <div>
    <!-- 区域1：基準値設定エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="form" :rules="rules" ref="formRef">
        <el-form-item label="基準年数" prop="thresholdYears">
          <el-input-number v-model="form.thresholdYears" :min="1" :precision="0" style="width: 160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Refresh" @click="handleReload">再表示</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 区域2：一覧エリア -->
    <div class="table-area">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        :row-class-name="rowClassName"
        :header-cell-style="LIST_TABLE_HEADER_STYLE"
      >
        <el-table-column prop="employeeId" label="社員ID" width="80" align="right" />
        <el-table-column prop="employeeName" label="社員氏名" min-width="120" />
        <el-table-column prop="firstDormitoryDate" label="初めて入寮日" width="140" />
        <el-table-column label="通算利用期間（日）" width="160" align="right">
          <template #default="{ row }">{{ row.occupiedDays }}</template>
        </el-table-column>
        <el-table-column label="現在の寮・部屋" min-width="180">
          <template #default="{ row }">
            {{ row.currentDormitoryName || '-' }} / {{ row.currentRoomName || '-' }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getLongTermResidentsApi } from '@/api/occupancyHistory'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const loading = ref(false)
const tableData = ref([])
const formRef = ref(null)

const form = reactive({
  thresholdYears: 3
})

const rules = {
  thresholdYears: [{ required: true, message: '1以上の整数を入力してください', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getLongTermResidentsApi({ thresholdYears: form.thresholdYears })
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

function handleReload() {
  fetchList()
}

/** 通算利用期間が基準年数（×365日）を超える行に警告色クラスを付与する */
function rowClassName({ row }) {
  const thresholdDays = form.thresholdYears * 365
  return row.occupiedDays > thresholdDays ? 'warning-row' : ''
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
:deep(.warning-row) {
  background-color: #fdf6ec;
}
</style>
