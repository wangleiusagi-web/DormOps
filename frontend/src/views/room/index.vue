<!--
  S05 部屋一覧画面（/dormitories/:dormitoryId/rooms）
  対応API：GET /api/rooms（dormitoryId条件）、DELETE /api/rooms/{id}
  「現在の状況」列は GET /api/rooms のレスポンス status（2026-06-23追加、No.27でboolean vacantから
  3値のstatusに変更。2026-06-24、No.0041で4値に拡張）をそのまま使用する。
  VACANT（空室）／OCCUPIED（入居中、定員未満）／FULL（満室、定員と同数）／OVERCAPACITY（超員、定員超過）。
  「入居中人数」列はレスポンスのactiveOccupantCount（No.0041で追加）を使用する。

  「部屋番号」列（roomNo）は寮単位の連番（1から開始）で、新規登録時にサーバー側で自動採番される
  （ユーザー入力不可）。主キーの「部屋ID」は一覧では表示しない（2026-06-24、No.0041で削除。
  部屋番号のみで参照・操作上十分なため。編集・削除操作の内部キーとしては引き続きrow.idを使用する）。
-->
<template>
  <div>
    <!-- 区域1：ヘッダー情報 -->
    <div class="search-area">
      <el-page-header :icon="ArrowLeft" @back="router.push('/dormitories')">
        <template #content>
          <span class="dormitory-header-name">{{ dormitoryInfo.dormitoryName || '寮' }}</span>
          <span class="dormitory-header-address">{{ dormitoryInfo.address }}</span>
        </template>
      </el-page-header>
    </div>

    <!-- 区域2・3：一覧エリア＋操作エリア -->
    <div class="table-area">
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleCreate">部屋を新規登録</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border stripe :header-cell-style="LIST_TABLE_HEADER_STYLE">
        <el-table-column prop="roomNo" label="部屋番号" width="90" align="right" />
        <el-table-column prop="roomName" label="部屋名称" min-width="100" />
        <el-table-column label="部屋面積（㎡）" width="130" align="right">
          <template #default="{ row }">{{ row.area ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="日額基準料金（円）" width="190" align="right">
          <template #default="{ row }">{{ formatAmount(row.dailyBaseRent) }}</template>
        </el-table-column>
        <el-table-column label="エアコン" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.hasAircon === 1" type="success">有</el-tag>
            <el-tag v-else type="info">無</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="定員" width="80" align="right" />
        <el-table-column prop="activeOccupantCount" label="入居中人数" width="100" align="right" />
        <el-table-column label="現在の状況" width="100">
          <template #default="{ row }">
            <el-tag :type="ROOM_STATUS_TAG_TYPE[row.status]">
              {{ ROOM_STATUS_LABEL[row.status] }}
            </el-tag>
          </template>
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { getRoomListApi, deleteRoomApi } from '@/api/room'
import { getDormitoryDetailApi } from '@/api/dormitory'
import { formatAmount } from '@/utils/format'
import { ROOM_STATUS_LABEL, ROOM_STATUS_TAG_TYPE } from '@/utils/constants'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const route = useRoute()
const router = useRouter()

const dormitoryId = route.params.dormitoryId

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dormitoryInfo = reactive({ dormitoryName: '', address: '' })

const pageQuery = reactive({
  page: 1,
  size: 10
})

/** ヘッダー情報（寮名称・住所）取得 */
async function fetchDormitoryInfo() {
  const res = await getDormitoryDetailApi(dormitoryId)
  dormitoryInfo.dormitoryName = res.data.dormitoryName
  dormitoryInfo.address = res.data.address
}

/** 部屋一覧データ取得 */
async function fetchList() {
  loading.value = true
  try {
    const res = await getRoomListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      dormitoryId
    })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 新規登録：S06（新規）へ遷移（寮IDをクエリで渡す） */
function handleCreate() {
  router.push({ path: '/rooms/new', query: { dormitoryId } })
}

/** 編集：S06（編集）へ遷移 */
function handleEdit(row) {
  router.push(`/rooms/${row.id}/edit`)
}

/** 論理削除 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `部屋「${row.roomName}」を削除します。よろしいですか？`,
      '確認',
      { confirmButtonText: 'OK', cancelButtonText: 'キャンセル', type: 'warning' }
    )
  } catch {
    return
  }

  await deleteRoomApi(row.id)
  ElMessage.success('削除しました')
  fetchList()
}

onMounted(() => {
  fetchDormitoryInfo()
  fetchList()
})
</script>

<style scoped>
.dormitory-header-name {
  font-weight: bold;
  margin-right: 12px;
}

.dormitory-header-address {
  color: #909399;
  font-size: 13px;
}
</style>
