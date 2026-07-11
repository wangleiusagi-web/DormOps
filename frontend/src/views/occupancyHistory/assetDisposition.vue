<!--
  S16 退去時備品処理画面（/occupancy-history/:id/asset-disposition）
  対応API：GET /api/occupancy-histories/{id}、GET /api/asset-dispositions（occupancyHistoryId条件）、
           GET /api/assets（status=0条件）、GET /api/storage-locations、POST /api/asset-dispositions
  バリデーション：04_画面詳細設計書.md S16に対応
    - 処理区分（各備品行）：必須選択（廃棄／保管／次回利用）
    - 保管場所（各備品行）：処理区分＝「保管」の場合のみ必須
    - 備考：任意、最大255文字
  S11（退寮処理）の「退寮確定して備品処理へ進む」から遷移する。対象備品は総務担当者が画面上で
  個別に選択する運用のため（02-5節）、使用中（status=0）の備品から選んで処理対象テーブルに追加する
  形式とする。既に処理済みの備品がある場合（再訪時）は参考表示のみ行う。
-->
<template>
  <div>
    <!-- 既処理分の参考表示（再訪時のみ） -->
    <div v-if="existingDispositions.length > 0" class="table-area" style="margin-bottom: 16px">
      <h4 style="margin: 0 0 12px">既に処理済みの備品</h4>
      <el-table :data="existingDispositions" border stripe size="small">
        <el-table-column prop="assetName" label="備品名称" min-width="120" />
        <el-table-column label="処理区分" width="100">
          <template #default="{ row }">{{ getLabelByValue(DISPOSITION_TYPE_OPTIONS, row.dispositionType) }}</template>
        </el-table-column>
        <el-table-column label="保管場所" min-width="120">
          <template #default="{ row }">{{ row.storageLocationName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="disposedAt" label="処理日" width="110" />
      </el-table>
    </div>

    <!-- 区域1：対象退去情報表示エリア -->
    <el-descriptions :column="2" border style="margin-bottom: 16px">
      <el-descriptions-item label="社員氏名">{{ target.employeeName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="寮名称・部屋名称">{{ target.dormitoryName }} / {{ target.roomName }}</el-descriptions-item>
      <el-descriptions-item label="退寮日">{{ target.moveOutDate || '-' }}</el-descriptions-item>
    </el-descriptions>

    <!-- 区域2：備品処理エリア -->
    <div class="table-area">
      <div class="table-toolbar">
        <el-select v-model="selectedAssetId" placeholder="使用中の備品を選択" filterable style="width: 240px">
          <el-option
            v-for="asset in availableAssetOptions"
            :key="asset.id"
            :label="asset.assetName"
            :value="asset.id"
          />
        </el-select>
        <el-button type="primary" :icon="Plus" :disabled="!selectedAssetId" @click="handleAddRow">
          処理対象に追加
        </el-button>
      </div>

      <el-table :data="rows" border stripe>
        <el-table-column prop="assetName" label="備品名称" min-width="120" />
        <el-table-column label="処理区分" width="220">
          <template #default="{ row }">
            <el-radio-group v-model="row.dispositionType">
              <el-radio
                v-for="opt in DISPOSITION_TYPE_OPTIONS"
                :key="opt.value"
                :value="opt.value"
              >
                {{ opt.label }}
              </el-radio>
            </el-radio-group>
          </template>
        </el-table-column>
        <el-table-column label="保管場所" width="180">
          <template #default="{ row }">
            <el-select
              v-model="row.storageLocationId"
              placeholder="保管場所を選択"
              :disabled="row.dispositionType !== DISPOSITION_TYPE.STORAGE"
              clearable
              style="width: 160px"
            >
              <el-option
                v-for="loc in storageLocationOptions"
                :key="loc.id"
                :label="loc.locationName"
                :value="loc.id"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="備考" min-width="160">
          <template #default="{ row }">
            <el-input v-model="row.remark" placeholder="任意" maxlength="255" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="70" fixed="right">
          <template #default="{ $index }">
            <el-button type="danger" link @click="handleRemoveRow($index)">削除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 区域3：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" :loading="submitting" @click="handleSubmit">備品処理を確定する</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getOccupancyHistoryDetailApi } from '@/api/occupancyHistory'
import { getAssetDispositionListApi, registerAssetDispositionsApi } from '@/api/assetDisposition'
import { getAssetListApi } from '@/api/asset'
import { getStorageLocationListApi } from '@/api/storageLocation'
import { ASSET_STATUS, DISPOSITION_TYPE, DISPOSITION_TYPE_OPTIONS, getLabelByValue } from '@/utils/constants'

const route = useRoute()
const router = useRouter()

const submitting = ref(false)
const target = reactive({
  employeeName: '',
  dormitoryName: '',
  roomName: '',
  moveOutDate: ''
})

const existingDispositions = ref([])
const assetOptions = ref([])
const storageLocationOptions = ref([])
const selectedAssetId = ref(null)
const rows = ref([])

/** 処理対象に既に追加済みの備品は選択肢から除外する */
const availableAssetOptions = computed(() => {
  const addedIds = new Set(rows.value.map((row) => row.assetId))
  return assetOptions.value.filter((asset) => !addedIds.has(asset.id))
})

async function fetchTarget() {
  try {
    const res = await getOccupancyHistoryDetailApi(route.params.id)
    Object.assign(target, res.data)
  } catch {
    router.push('/occupancy-history')
  }
}

async function fetchExistingDispositions() {
  const res = await getAssetDispositionListApi({ occupancyHistoryId: route.params.id })
  existingDispositions.value = res.data
}

async function fetchAssetOptions() {
  const res = await getAssetListApi({ page: 1, size: 1000, status: ASSET_STATUS.IN_USE })
  assetOptions.value = res.data.list
}

async function fetchStorageLocationOptions() {
  const res = await getStorageLocationListApi({ page: 1, size: 1000 })
  storageLocationOptions.value = res.data.list
}

function handleAddRow() {
  const asset = assetOptions.value.find((item) => item.id === selectedAssetId.value)
  if (!asset) return

  rows.value.push({
    assetId: asset.id,
    assetName: asset.assetName,
    dispositionType: null,
    storageLocationId: null,
    remark: ''
  })
  selectedAssetId.value = null
}

function handleRemoveRow(index) {
  rows.value.splice(index, 1)
}

async function handleSubmit() {
  if (rows.value.length === 0) {
    ElMessage.warning('処理対象の備品を追加してください')
    return
  }
  for (const row of rows.value) {
    if (row.dispositionType === null || row.dispositionType === undefined) {
      ElMessage.warning(`「${row.assetName}」の処理区分を選択してください`)
      return
    }
    if (row.dispositionType === DISPOSITION_TYPE.STORAGE && !row.storageLocationId) {
      ElMessage.warning(`「${row.assetName}」の保管場所を選択してください`)
      return
    }
  }

  submitting.value = true
  try {
    await registerAssetDispositionsApi({
      occupancyHistoryId: route.params.id,
      items: rows.value.map((row) => ({
        assetId: row.assetId,
        dispositionType: row.dispositionType,
        storageLocationId: row.dispositionType === DISPOSITION_TYPE.STORAGE ? row.storageLocationId : undefined,
        remark: row.remark || undefined
      }))
    })
    ElMessage.success('備品処理を登録しました')
    router.push('/occupancy-history')
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.push('/occupancy-history')
}

onMounted(() => {
  fetchTarget()
  fetchExistingDispositions()
  fetchAssetOptions()
  fetchStorageLocationOptions()
})
</script>
