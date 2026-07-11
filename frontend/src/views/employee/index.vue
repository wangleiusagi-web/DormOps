<!--
  S07 入居者一覧画面（/employees）
  対応API：GET /api/employees、DELETE /api/employees/{id}
  「現在の入居状況」列は GET /api/employees のレスポンス currentDormitoryName／currentRoomName
  （string、null可。2026-06-23追加）を使用する。currentDormitoryNameがnullの場合は
  「在寮中の部屋なし」、そうでない場合は「寮名称 / 部屋名称」を表示する。

  列順はS08入居者編集画面（氏名→社員ID→性別→入居者区分→所属・事業部）に合わせている。
  先頭列「ID」は主キー（一覧の先頭にID列を配置する規約。06_課題一覧.md No.2）、
  3列目「社員ID」は会社発行の社員番号employeeNo（No.3で追加）。同じ「社員ID」という
  ラベルが別フィールド（主キーid）を指す事態を避けるため、先頭列は「ID」と表記する
  （2026-06-23、06_課題一覧.md No.24で確定）。

  「操作」列：未入居（currentDormitoryNameがnull）の場合は「入寮」ボタン（S09へemployeeId付きで
  遷移）、入居中の場合は「退寮」ボタン（S11へcurrentOccupancyId付きで遷移）を表示する
  （2026-06-23、06_課題一覧.md No.32）。
-->
<template>
  <div>
    <!-- 区域1：検索エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="氏名">
          <el-input
            v-model="searchForm.employeeName"
            placeholder="氏名を入力（部分一致）"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="性別">
          <el-select v-model="searchForm.gender" placeholder="すべて" clearable style="width: 140px">
            <el-option label="すべて" value="" />
            <el-option
              v-for="opt in GENDER_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="入居者区分">
          <el-select v-model="searchForm.employeeType" placeholder="すべて" clearable style="width: 180px">
            <el-option label="すべて" value="" />
            <el-option
              v-for="opt in EMPLOYEE_TYPE_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="入居状況">
          <el-select v-model="searchForm.occupancyStatus" placeholder="すべて" clearable style="width: 160px">
            <el-option label="すべて" value="" />
            <el-option label="在寮中" :value="0" />
            <el-option label="未入居・退寮済" :value="1" />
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
        <el-table-column prop="id" label="ID" width="42" align="right" />
        <el-table-column prop="employeeName" label="氏名" min-width="96" />
        <el-table-column prop="employeeNo" label="社員ID" width="72">
          <template #default="{ row }">{{ row.employeeNo || '-' }}</template>
        </el-table-column>
        <el-table-column label="性別" width="80">
          <template #default="{ row }">{{ getLabelByValue(GENDER_OPTIONS, row.gender) }}</template>
        </el-table-column>
        <el-table-column label="入居者区分" width="120">
          <template #default="{ row }">{{ getLabelByValue(EMPLOYEE_TYPE_OPTIONS, row.employeeType) }}</template>
        </el-table-column>
        <el-table-column prop="department" label="所属事業部" min-width="140">
          <template #default="{ row }">{{ row.department || '-' }}</template>
        </el-table-column>
        <el-table-column label="現在の入居状況" width="200">
          <template #default="{ row }">
            {{ row.currentDormitoryName ? `${row.currentDormitoryName} / ${row.currentRoomName}` : '在寮中の部屋なし' }}
          </template>
        </el-table-column>
        <el-table-column prop="lastMoveInDate" label="直近の入寮日" width="120">
          <template #default="{ row }">{{ row.lastMoveInDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="lastMoveOutDate" label="直近の退寮日" width="120">
          <template #default="{ row }">{{ row.lastMoveOutDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="165" fixed="right">
          <template #default="{ row }">
            <el-button v-if="!row.currentDormitoryName" type="success" link @click="handleCheckIn(row)">入寮</el-button>
            <el-button v-else type="warning" link @click="handleCheckOut(row)">退寮</el-button>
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
import { getEmployeeListApi, deleteEmployeeApi } from '@/api/employee'
import { EMPLOYEE_TYPE_OPTIONS, GENDER_OPTIONS, getLabelByValue } from '@/utils/constants'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const searchForm = reactive({
  employeeName: '',
  employeeType: '',
  gender: '',
  occupancyStatus: ''
})

const pageQuery = reactive({
  page: 1,
  size: 10
})

async function fetchList() {
  loading.value = true
  try {
    const res = await getEmployeeListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      employeeName: searchForm.employeeName || undefined,
      employeeType: searchForm.employeeType || undefined,
      gender: searchForm.gender || undefined,
      // occupancyStatusは0（在寮中）が有効値のため、空文字のみをundefinedに変換する（||だと0が消えてしまう）
      occupancyStatus: searchForm.occupancyStatus === '' ? undefined : searchForm.occupancyStatus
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
  searchForm.employeeName = ''
  searchForm.employeeType = ''
  searchForm.gender = ''
  searchForm.occupancyStatus = ''
  handleSearch()
}

function handleCreate() {
  router.push('/employees/new')
}

function handleEdit(row) {
  router.push(`/employees/${row.id}/edit`)
}

/** 未入居の入居者をS09（入寮登録）へ、当該入居者を事前選択した状態で遷移する（06_課題一覧.md No.32） */
function handleCheckIn(row) {
  router.push({ path: '/occupancy-history/new', query: { employeeId: row.id, from: 'employeeList' } })
}

/** 入居中の入居者をS11（退寮処理）へ、現在有効な入居履歴を指定して遷移する（06_課題一覧.md No.32） */
function handleCheckOut(row) {
  router.push(`/occupancy-history/${row.currentOccupancyId}/checkout`)
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `入居者「${row.employeeName}」を削除します。よろしいですか？`,
      '確認',
      { confirmButtonText: 'OK', cancelButtonText: 'キャンセル', type: 'warning' }
    )
  } catch {
    return
  }

  await deleteEmployeeApi(row.id)
  ElMessage.success('削除しました')
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>
