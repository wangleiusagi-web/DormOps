<!--
  S02 ダッシュボード画面（/menu）
  2026-06-22、ユーザー提示のモックアップ画像（画面レイアウトサンプル.png）に合わせて3段構成に再構成。
  2026-06-24、06_課題一覧.md No.0036で2段構成に変更。
  2026-06-27、06_課題一覧.md No.0063で以下を変更：
    ・「寮別入居率（横棒グラフ）」を削除（寮一覧画面で確認可能なため）
    ・「当月の寮の総コスト内訳」円グラフを「部屋ステータス全体」の下に追加
    ・「当月の応収寮費・入居者区分別」円グラフを「入居者の社員区分割合」の下に追加

  構成：
  - 区域1（KPIカード行）：入居率／空室数／入居者数／長期滞在警告／当月の寮の総コスト／当月の応収寮費
  - 区域2（上段グラフ）：部屋ステータス全体（ドーナツ図）／入居者の社員区分割合（円グラフ）
  - 区域3（下段グラフ）：当月の寮の総コスト内訳（円グラフ）／当月の応収寮費・入居者区分別（円グラフ）

  呼び出しチェーン：
  views/menu/index.vue  onMounted()
      ↓
  api/dormitory.js getDormitoryListApi() / api/room.js getRoomListApi(), getVacantRoomsApi()
  api/employee.js getEmployeeListApi() / api/occupancyHistory.js getLongTermResidentsApi(),
  getMonthlyReceivableAmountApi(), getMonthlyReceivableBreakdownApi()
  api/dormitoryCost.js getMonthlyTotalAmountApi(), getDormitoryCostListApi()
      ↓
  バックエンド DormitoryController / RoomController / EmployeeController / OccupancyHistoryController /
             DormitoryCostController

  注意：「寮」は会社が賃貸するマンション・団地内の一室・一区画であり、「一棟の建物」を指すものではない
  （2026-06-23、06_課題一覧.md No.1で確定）。
-->
<template>
  <div class="dashboard-page">
    <!-- 区域1：KPIカード行 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col v-for="item in kpiItems" :key="item.label" :span="kpiSpan">
        <el-card shadow="never" class="kpi-card">
          <div class="kpi-card-icon" :style="{ backgroundColor: item.color }">
            <el-icon :size="20"><component :is="item.icon" /></el-icon>
          </div>
          <div class="kpi-card-body">
            <div class="kpi-card-label">{{ item.label }}</div>
            <div class="kpi-card-value" v-loading="kpiLoading">
              {{ item.value }}<span class="kpi-card-unit">{{ item.unit }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 区域2：上段グラフ（部屋ステータス全体 / 入居者の社員区分割合） -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never" class="panel-card">
          <template #header><span>部屋ステータス全体</span></template>
          <div ref="roomStatusChartRef" class="chart-box" v-loading="dormStatsLoading"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="panel-card">
          <template #header><span>入居者の社員区分割合</span></template>
          <div ref="employeeTypeChartRef" class="chart-box" v-loading="employeeStatsLoading"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 区域3：下段グラフ（2026-06-27追加）
         当月の寮の総コスト内訳 / 当月の応収寮費・入居者区分別 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never" class="panel-card">
          <template #header><span>当月の寮の総コスト（費目別）</span></template>
          <div ref="totalCostBreakdownChartRef" class="chart-box" v-loading="costBreakdownLoading"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="panel-card">
          <template #header><span>当月の応収寮費（入居者区分別）</span></template>
          <div ref="receivableBreakdownChartRef" class="chart-box" v-loading="receivableBreakdownLoading"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  House,
  User,
  Warning,
  Money,
  Wallet,
  TrendCharts
} from '@element-plus/icons-vue'
import { getDormitoryListApi } from '@/api/dormitory'
import { getRoomListApi, getVacantRoomsApi } from '@/api/room'
import { getEmployeeListApi } from '@/api/employee'
import { getLongTermResidentsApi, getMonthlyReceivableAmountApi, getMonthlyReceivableBreakdownApi } from '@/api/occupancyHistory'
import { getDormitoryCostListApi, getMonthlyTotalAmountApi } from '@/api/dormitoryCost'
import { EMPLOYEE_TYPE_OPTIONS, ROOM_STATUS } from '@/utils/constants'
import { formatAmount } from '@/utils/format'
import { formatYearMonth } from '@/utils/date'

// 長期利用者の判定基準年数（S12のデフォルト値と統一する）
const LONG_TERM_THRESHOLD_YEARS = 3
// 一覧APIから全件取得する際の上限件数
const FETCH_ALL_SIZE = 1000
// 5色パレット（区分値系グラフで共通使用）
const CHART_COLORS_5 = ['#2f6b52', '#5c9a7e', '#e6a23c', '#3a7ca5', '#909399']

/* ===================== KPIカード ===================== */
const kpiLoading = ref(false)

const kpiData = reactive({
  occupancyRate: 0,
  vacantRoomCount: 0,
  employeeCount: 0,
  longTermResidentCount: 0,
  totalCost: 0,
  receivableAmount: 0
})

const kpiSpan = computed(() => Math.floor(24 / kpiItems.value.length))

const kpiItems = computed(() => [
  { label: '入居率', value: kpiData.occupancyRate, unit: '%', icon: TrendCharts, color: '#2f6b52' },
  { label: '空室数', value: kpiData.vacantRoomCount, unit: '室', icon: House, color: '#5c9a7e' },
  { label: '入居者数', value: kpiData.employeeCount, unit: '名', icon: User, color: '#3d8c6c' },
  { label: '長期滞在警告', value: kpiData.longTermResidentCount, unit: '名', icon: Warning, color: '#c98a2c' },
  { label: '当月の寮の総コスト', value: formatAmount(kpiData.totalCost), unit: '円', icon: Money, color: '#a0522d' },
  { label: '当月の応収寮費', value: formatAmount(kpiData.receivableAmount), unit: '円', icon: Wallet, color: '#3a7ca5' }
])

/* ===================== 寮別稼働状況（KPI入居率 + 部屋ステータス全体グラフ） ===================== */
const dormStatsLoading = ref(false)
const dormStats = ref([])

async function fetchDormStats() {
  dormStatsLoading.value = true
  try {
    const [dormRes, roomRes] = await Promise.all([
      getDormitoryListApi({ page: 1, size: FETCH_ALL_SIZE }),
      getRoomListApi({ page: 1, size: FETCH_ALL_SIZE })
    ])
    const dormList = dormRes.data.list
    const roomList = roomRes.data.list

    dormStats.value = dormList.map((dorm) => {
      const roomsOfDorm = roomList.filter((room) => room.dormitoryId === dorm.id)
      const totalRoomCount = roomsOfDorm.length
      const vacantCount = roomsOfDorm.filter((room) => room.status === ROOM_STATUS.VACANT).length
      const occupiedCount = totalRoomCount - vacantCount
      return { totalRoomCount, occupiedCount, vacantCount }
    })

    const totalRooms = roomList.length
    const totalOccupied = roomList.filter((room) => room.status !== ROOM_STATUS.VACANT).length
    kpiData.occupancyRate = totalRooms > 0 ? Math.round((totalOccupied / totalRooms) * 100) : 0

    renderRoomStatusChart()
  } finally {
    dormStatsLoading.value = false
  }
}

/* ===================== 空室数（KPI用） ===================== */
async function fetchVacantRoomCount() {
  const res = await getVacantRoomsApi({})
  kpiData.vacantRoomCount = res.data.length
}

/* ===================== 入居者数・社員区分割合 ===================== */
const employeeStatsLoading = ref(false)
const employeeTypeStats = ref([])

async function fetchEmployeeStats() {
  employeeStatsLoading.value = true
  try {
    const res = await getEmployeeListApi({ page: 1, size: FETCH_ALL_SIZE })
    const list = res.data.list
    kpiData.employeeCount = res.data.total

    const countMap = new Map()
    list.forEach((emp) => {
      countMap.set(emp.employeeType, (countMap.get(emp.employeeType) || 0) + 1)
    })
    employeeTypeStats.value = EMPLOYEE_TYPE_OPTIONS
      .map((opt) => ({ name: opt.label, value: countMap.get(opt.value) || 0 }))
      .filter((item) => item.value > 0)

    renderEmployeeTypeChart()
  } finally {
    employeeStatsLoading.value = false
  }
}

/* ===================== 長期滞在警告（KPI用） ===================== */
async function fetchLongTermResidentCount() {
  const res = await getLongTermResidentsApi({ thresholdYears: LONG_TERM_THRESHOLD_YEARS })
  kpiData.longTermResidentCount = res.data.length
}

/* ===================== 当月の応収寮費合計（KPI用） ===================== */
async function fetchMonthlyReceivableAmount() {
  const res = await getMonthlyReceivableAmountApi()
  kpiData.receivableAmount = Number(res.data) || 0
}

/* ===================== 当月の寮の総コスト合計（KPI用） ===================== */
async function fetchMonthlyTotalCost() {
  const res = await getMonthlyTotalAmountApi()
  kpiData.totalCost = Number(res.data) || 0
}

/* ===================== 当月の寮の総コスト内訳（区域3左グラフ用） ===================== */
const costBreakdownLoading = ref(false)
const totalCostBreakdownData = ref([])

async function fetchMonthlyTotalBreakdown() {
  costBreakdownLoading.value = true
  try {
    const currentMonth = formatYearMonth(new Date())
    const res = await getDormitoryCostListApi({ fromYearMonth: currentMonth, toYearMonth: currentMonth, size: 100 })
    const list = res.data.list || []

    let rent = 0, managementFee = 0, electricityFee = 0, waterFee = 0, otherFee = 0
    list.forEach((item) => {
      rent += Number(item.rent) || 0
      managementFee += Number(item.managementFee) || 0
      electricityFee += Number(item.electricityFee) || 0
      waterFee += Number(item.waterFee) || 0
      otherFee += Number(item.otherFee) || 0
    })

    totalCostBreakdownData.value = [
      { name: '家賃', value: rent },
      { name: '管理費', value: managementFee },
      { name: '電気費', value: electricityFee },
      { name: '水道費', value: waterFee },
      { name: 'その他', value: otherFee }
    ].filter((item) => item.value > 0)

    renderTotalCostBreakdownChart()
  } finally {
    costBreakdownLoading.value = false
  }
}

/* ===================== 当月の応収寮費・入居者区分別（区域3右グラフ用） ===================== */
const receivableBreakdownLoading = ref(false)
const receivableBreakdownData = ref([])

async function fetchMonthlyReceivableBreakdown() {
  receivableBreakdownLoading.value = true
  try {
    const res = await getMonthlyReceivableBreakdownApi()
    const list = res.data || []

    const typeMap = new Map(EMPLOYEE_TYPE_OPTIONS.map((opt) => [opt.value, opt.label]))
    receivableBreakdownData.value = list
      .filter((item) => Number(item.amount) > 0)
      .map((item) => ({
        name: typeMap.get(item.employeeType) || `区分${item.employeeType}`,
        value: Number(item.amount)
      }))

    renderReceivableBreakdownChart()
  } finally {
    receivableBreakdownLoading.value = false
  }
}

/* ===================== Echartsグラフ ===================== */
const roomStatusChartRef = ref(null)
const employeeTypeChartRef = ref(null)
const totalCostBreakdownChartRef = ref(null)
const receivableBreakdownChartRef = ref(null)
let roomStatusChart = null
let employeeTypeChart = null
let totalCostBreakdownChart = null
let receivableBreakdownChart = null

/** 部屋ステータス全体（ドーナツ図：入居中／空き） */
function renderRoomStatusChart() {
  nextTick(() => {
    if (!roomStatusChartRef.value) return
    if (!roomStatusChart) {
      roomStatusChart = echarts.init(roomStatusChartRef.value)
    }
    const occupied = dormStats.value.reduce((sum, item) => sum + item.occupiedCount, 0)
    const vacant = dormStats.value.reduce((sum, item) => sum + item.vacantCount, 0)
    roomStatusChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}室（{d}%）' },
      legend: { bottom: 0 },
      color: ['#2f6b52', '#cee5da'],
      series: [
        {
          type: 'pie',
          radius: ['45%', '70%'],
          avoidLabelOverlap: false,
          label: { show: true, formatter: '{b}\n{c}室' },
          data: [
            { name: '入居中', value: occupied },
            { name: '空き', value: vacant }
          ]
        }
      ]
    })
  })
}

/** 入居者の社員区分割合（円グラフ） */
function renderEmployeeTypeChart() {
  nextTick(() => {
    if (!employeeTypeChartRef.value) return
    if (!employeeTypeChart) {
      employeeTypeChart = echarts.init(employeeTypeChartRef.value)
    }
    employeeTypeChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}名（{d}%）' },
      legend: { bottom: 0 },
      color: CHART_COLORS_5,
      series: [
        {
          type: 'pie',
          radius: '65%',
          label: { show: true, formatter: '{b}\n{c}名（{d}%）' },
          data: employeeTypeStats.value
        }
      ]
    })
  })
}

/** 当月の寮の総コスト・費目別内訳（円グラフ） */
function renderTotalCostBreakdownChart() {
  nextTick(() => {
    if (!totalCostBreakdownChartRef.value) return
    if (!totalCostBreakdownChart) {
      totalCostBreakdownChart = echarts.init(totalCostBreakdownChartRef.value)
    }
    totalCostBreakdownChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}円（{d}%）' },
      legend: { bottom: 0 },
      color: CHART_COLORS_5,
      series: [
        {
          type: 'pie',
          radius: '65%',
          label: { show: true, formatter: '{b}\n{d}%' },
          data: totalCostBreakdownData.value
        }
      ]
    })
  })
}

/** 当月の応収寮費・入居者区分別内訳（円グラフ） */
function renderReceivableBreakdownChart() {
  nextTick(() => {
    if (!receivableBreakdownChartRef.value) return
    if (!receivableBreakdownChart) {
      receivableBreakdownChart = echarts.init(receivableBreakdownChartRef.value)
    }
    receivableBreakdownChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}円（{d}%）' },
      legend: { bottom: 0 },
      color: CHART_COLORS_5,
      series: [
        {
          type: 'pie',
          radius: '65%',
          label: { show: true, formatter: '{b}\n{d}%' },
          data: receivableBreakdownData.value
        }
      ]
    })
  })
}

function resizeCharts() {
  roomStatusChart?.resize()
  employeeTypeChart?.resize()
  totalCostBreakdownChart?.resize()
  receivableBreakdownChart?.resize()
}

onMounted(() => {
  fetchDormStats()
  fetchVacantRoomCount()
  fetchEmployeeStats()
  fetchLongTermResidentCount()
  fetchMonthlyReceivableAmount()
  fetchMonthlyTotalCost()
  fetchMonthlyTotalBreakdown()
  fetchMonthlyReceivableBreakdown()
  window.addEventListener('resize', resizeCharts)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeCharts)
  roomStatusChart?.dispose()
  employeeTypeChart?.dispose()
  totalCostBreakdownChart?.dispose()
  receivableBreakdownChart?.dispose()
})
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ===== 区域1：KPIカード ===== */
.kpi-row {
  margin-bottom: 0;
}

.kpi-card {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.kpi-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
}

.kpi-card-icon {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.kpi-card-body {
  flex: 1;
  min-width: 0;
}

.kpi-card-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.kpi-card-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  min-height: 30px;
  line-height: 30px;
}

.kpi-card-unit {
  font-size: 13px;
  font-weight: 400;
  color: #909399;
  margin-left: 4px;
}

/* ===== 区域2・3：グラフ ===== */
.panel-card {
  height: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.chart-row {
  margin-bottom: 4px;
}

.chart-box {
  width: 100%;
  height: 260px;
}
</style>
