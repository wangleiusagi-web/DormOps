<!--
  S17 備品保管管理画面（/asset-storage）
  対応API：GET /api/assets（status=1条件）、PUT /api/assets/{id}（保管場所変更）、
           GET /api/storage-locations、POST /api/storage-locations、PUT /api/storage-locations/{id}
  保管場所マスタ（storage_location）の新規登録・編集UIがStage6に未記載だったため
  （POST／PUT /api/storage-locationsはAPI仕様書には定義済み）、2026-06-24の実装時に区域3として
  簡易管理機能（一覧＋登録／編集フォーム、S15と同じパターン）を補完した。
-->
<template>
  <div>
    <!-- 区域1：検索エリア -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="保管場所">
          <el-select v-model="searchForm.storageLocationId" placeholder="すべて" clearable style="width: 200px">
            <el-option label="すべて" value="" />
            <el-option
              v-for="loc in storageLocationOptions"
              :key="loc.id"
              :label="loc.locationName"
              :value="loc.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">検索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 区域2：一覧エリア -->
    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" border stripe :header-cell-style="LIST_TABLE_HEADER_STYLE">
        <el-table-column prop="assetName" label="備品名称" min-width="120" />
        <el-table-column label="備品種別" width="120">
          <template #default="{ row }">{{ row.assetType || '-' }}</template>
        </el-table-column>
        <el-table-column label="保管場所" min-width="140">
          <template #default="{ row }">{{ row.storageLocationName || '-' }}</template>
        </el-table-column>
        <el-table-column label="ステータス" width="100">
          <template #default="{ row }">
            <el-tag :type="ASSET_STATUS_TAG_TYPE[row.status]">{{ ASSET_STATUS_LABEL[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="storageStartDate" label="保管開始日" width="110" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleChangeLocation(row)">保管場所変更</el-button>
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

    <!-- 区域3：保管場所マスタ管理エリア（2026-06-24補完） -->
    <div class="table-area" style="margin-top: 16px">
      <h4 style="margin: 0 0 12px">保管場所マスタ管理</h4>
      <el-table :data="storageLocationOptions" border stripe size="small">
        <el-table-column prop="locationName" label="保管場所名称" min-width="140" />
        <el-table-column label="備考" min-width="160">
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEditLocation(row)">編集</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-form ref="locationFormRef" :model="locationForm" :rules="locationRules" inline style="margin-top: 16px">
        <el-form-item label="名称" prop="locationName">
          <el-input v-model="locationForm.locationName" placeholder="例：本社地下倉庫A" maxlength="100" />
        </el-form-item>
        <el-form-item label="備考" prop="remark">
          <el-input v-model="locationForm.remark" placeholder="任意" maxlength="255" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="locationSubmitting" @click="handleSubmitLocation">
            {{ isEditingLocation ? '更新' : '登録' }}
          </el-button>
          <el-button v-if="isEditingLocation" @click="handleResetLocationForm">キャンセル</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 保管場所変更ダイアログ -->
    <el-dialog v-model="changeLocationDialogVisible" title="保管場所変更" width="400px">
      <el-form label-width="100px">
        <el-form-item label="備品名称">
          <span>{{ changeLocationTarget?.assetName }}</span>
        </el-form-item>
        <el-form-item label="新しい保管場所">
          <el-select v-model="newStorageLocationId" placeholder="保管場所を選択" style="width: 100%">
            <el-option
              v-for="loc in storageLocationOptions"
              :key="loc.id"
              :label="loc.locationName"
              :value="loc.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changeLocationDialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="changeLocationSubmitting" @click="handleConfirmChangeLocation">
          変更する
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getAssetListApi, updateAssetApi } from '@/api/asset'
import { getStorageLocationListApi, createStorageLocationApi, updateStorageLocationApi } from '@/api/storageLocation'
import { ASSET_STATUS, ASSET_STATUS_LABEL, ASSET_STATUS_TAG_TYPE } from '@/utils/constants'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const storageLocationOptions = ref([])

const searchForm = reactive({
  storageLocationId: ''
})

const pageQuery = reactive({
  page: 1,
  size: 10
})

async function fetchStorageLocationOptions() {
  const res = await getStorageLocationListApi({ page: 1, size: 1000 })
  storageLocationOptions.value = res.data.list
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getAssetListApi({
      page: pageQuery.page,
      size: pageQuery.size,
      status: ASSET_STATUS.IN_STORAGE,
      storageLocationId: searchForm.storageLocationId || undefined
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

/* ===================== 保管場所変更ダイアログ ===================== */
const changeLocationDialogVisible = ref(false)
const changeLocationSubmitting = ref(false)
const changeLocationTarget = ref(null)
const newStorageLocationId = ref(null)

function handleChangeLocation(row) {
  changeLocationTarget.value = row
  newStorageLocationId.value = row.storageLocationId
  changeLocationDialogVisible.value = true
}

async function handleConfirmChangeLocation() {
  if (!newStorageLocationId.value) {
    ElMessage.warning('保管場所を選択してください')
    return
  }

  changeLocationSubmitting.value = true
  try {
    await updateAssetApi(changeLocationTarget.value.id, {
      assetName: changeLocationTarget.value.assetName,
      assetType: changeLocationTarget.value.assetType,
      storageLocationId: newStorageLocationId.value
    })
    ElMessage.success('保管場所を変更しました')
    changeLocationDialogVisible.value = false
    fetchList()
  } finally {
    changeLocationSubmitting.value = false
  }
}

/* ===================== 保管場所マスタ管理 ===================== */
const locationFormRef = ref(null)
const locationSubmitting = ref(false)
const editingLocationId = ref(null)
const isEditingLocation = ref(false)

const locationForm = reactive({
  locationName: '',
  remark: ''
})

const locationRules = {
  locationName: [
    { required: true, message: '名称を入力してください', trigger: 'blur' },
    { max: 100, message: '100文字以内で入力してください', trigger: 'blur' }
  ],
  remark: [{ max: 255, message: '255文字以内で入力してください', trigger: 'blur' }]
}

function handleEditLocation(row) {
  editingLocationId.value = row.id
  isEditingLocation.value = true
  locationForm.locationName = row.locationName
  locationForm.remark = row.remark || ''
}

function handleResetLocationForm() {
  editingLocationId.value = null
  isEditingLocation.value = false
  locationForm.locationName = ''
  locationForm.remark = ''
  locationFormRef.value?.clearValidate()
}

async function handleSubmitLocation() {
  const valid = await locationFormRef.value.validate().catch(() => false)
  if (!valid) return

  locationSubmitting.value = true
  try {
    if (isEditingLocation.value) {
      await updateStorageLocationApi(editingLocationId.value, { ...locationForm })
      ElMessage.success('更新しました')
    } else {
      await createStorageLocationApi({ ...locationForm })
      ElMessage.success('登録しました')
    }
    handleResetLocationForm()
    fetchStorageLocationOptions()
  } finally {
    locationSubmitting.value = false
  }
}

onMounted(() => {
  fetchStorageLocationOptions()
  fetchList()
})
</script>
