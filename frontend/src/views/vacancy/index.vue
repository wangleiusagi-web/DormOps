<!--
  S13 空き室一覧画面（/vacancies）
  対応API：GET /api/rooms/vacancies（性別条件・includeVacant/includeOccupied/includeFull/includeOvercapacity条件対応）
  「空室」「入居中」「満室」「超員」の4区分チェックボックスで表示対象を切り替える（S05部屋一覧の
  「現在の状況」と同じ4区分。画面初期化時デフォルト：空室ON・入居中ON・満室OFF・超員OFF。
  2026-06-24、06_課題一覧.md No.0040で2区分（空き室／満員）として追加したが、No.0045で
  S05と同じ4区分に分割し、個別の絞り込み（例：超員のみ表示）を可能にした）。
  満員の部屋も表示され得るようになったため、「状況」列を再追加した（No.0018で一度削除したが、
  No.0040で実際の状況を返すようになったため再度意味を持つ）。「部屋ID」列は引き続き非表示
  （2026-06-23、06_課題一覧.md No.17）。
  「この部屋に入寮登録する」リンクをクリックすると、dormitoryId・roomIdをクエリで渡してS09へ遷移する
  （2026-06-23、06_課題一覧.md No.8でdormitoryIdを追加。以前はroomIdのみ渡し寮名称で再検索する実装だったが機能していなかった）。
  満員・定員超過の部屋でも、No.27（定員は強制制約ではない）の確定方針によりボタンは無効化しない。

  2026-06-25、06_課題一覧.md No.0053・No.0054で変更：
  - 一覧に「エアコン」列を寮種別と定員の間に追加（No.0053）。
  - 検索条件「入居予定者の性別」を単一選択（指定なし／男性／女性）からチェックボックス（男性／女性、
    複数選択可）に変更し、「表示対象」と同じUXに統一。検索条件に「エアコン」（有／無）チェックボックスを追加。
    既存の2つのチェックボックス群（性別・表示対象）および新設のエアコン群は、それぞれ枠線で囲み区別する（No.0054）。
-->
<template>
  <div>
    <!-- 区域1：検索条件エリア -->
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
        <el-form-item label="入居予定者の性別">
          <span class="checkbox-group-box">
            <el-checkbox v-model="searchForm.includeMale">男性</el-checkbox>
            <el-checkbox v-model="searchForm.includeFemale">女性</el-checkbox>
          </span>
        </el-form-item>
        <el-form-item label="エアコン">
          <span class="checkbox-group-box">
            <el-checkbox v-model="searchForm.includeAirconYes">有</el-checkbox>
            <el-checkbox v-model="searchForm.includeAirconNo">無</el-checkbox>
          </span>
        </el-form-item>
        <el-form-item label="表示対象">
          <span class="checkbox-group-box">
            <el-checkbox v-model="searchForm.includeVacant">空室</el-checkbox>
            <el-checkbox v-model="searchForm.includeOccupied">入居中</el-checkbox>
            <el-checkbox v-model="searchForm.includeFull">満室</el-checkbox>
            <el-checkbox v-model="searchForm.includeOvercapacity">超員</el-checkbox>
          </span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">検索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 区域2：一覧エリア -->
    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" border stripe :header-cell-style="LIST_TABLE_HEADER_STYLE">
        <el-table-column prop="dormitoryName" label="寮名称" min-width="70" />
        <el-table-column prop="roomName" label="部屋名称" min-width="60" />
        <el-table-column label="部屋面積（㎡）" width="156" align="right">
          <template #default="{ row }">{{ row.area ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="寮種別" width="100">
          <template #default="{ row }">{{ getLabelByValue(DORMITORY_TYPE_OPTIONS, row.dormitoryType) }}</template>
        </el-table-column>
        <el-table-column label="エアコン" width="90" align="center">
          <template #default="{ row }">{{ row.hasAircon ? '有' : '無' }}</template>
        </el-table-column>
        <el-table-column prop="capacity" label="定員" width="80" align="right" />
        <el-table-column prop="activeOccupantCount" label="入居人数" width="90" align="right" />
        <el-table-column label="状況" width="100">
          <template #default="{ row }">
            <el-tag :type="ROOM_STATUS_TAG_TYPE[row.status]">
              {{ ROOM_STATUS_LABEL[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleCheckIn(row)">
              この部屋に入寮登録する
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getVacantRoomsApi } from '@/api/room'
import { getDormitoryListApi } from '@/api/dormitory'
import {
  DORMITORY_TYPE_OPTIONS,
  ROOM_STATUS_LABEL,
  ROOM_STATUS_TAG_TYPE,
  getLabelByValue
} from '@/utils/constants'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const dormitoryOptions = ref([])

const searchForm = reactive({
  dormitoryId: '',
  includeMale: true,
  includeFemale: true,
  includeAirconYes: true,
  includeAirconNo: true,
  includeVacant: true,
  includeOccupied: true,
  includeFull: false,
  includeOvercapacity: false
})

async function fetchDormitoryOptions() {
  const res = await getDormitoryListApi({ page: 1, size: 1000 })
  dormitoryOptions.value = res.data.list
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getVacantRoomsApi({
      dormitoryId: searchForm.dormitoryId || undefined,
      includeMale: searchForm.includeMale,
      includeFemale: searchForm.includeFemale,
      includeAirconYes: searchForm.includeAirconYes,
      includeAirconNo: searchForm.includeAirconNo,
      includeVacant: searchForm.includeVacant,
      includeOccupied: searchForm.includeOccupied,
      includeFull: searchForm.includeFull,
      includeOvercapacity: searchForm.includeOvercapacity
    })
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  fetchList()
}

/** 空き部屋・寮を選択した状態でS09（入寮登録）へ遷移する */
function handleCheckIn(row) {
  router.push({
    path: '/occupancy-history/new',
    query: { dormitoryId: row.dormitoryId, roomId: row.roomId, from: 'vacancyList' }
  })
}

onMounted(() => {
  fetchDormitoryOptions()
  fetchList()
})
</script>

<style scoped>
/* チェックボックス群の境界を視覚的に区別する枠（2026-06-25、06_課題一覧.md No.0054） */
.checkbox-group-box {
  display: inline-flex;
  gap: 12px;
  padding: 4px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
</style>
