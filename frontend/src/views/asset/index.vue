<!--
  S15 備品マスタ一覧・登録画面（/assets）
  対応API：GET /api/assets、POST /api/assets、PUT /api/assets/{id}
  バリデーション：04_画面詳細設計書.md S15に対応
    - 備品名称：必須、最大100文字
    - 備品種別：任意、最大100文字
  一覧＋登録フォームを同一画面に表示する（Stage6設計どおり）。各行の「編集」リンクで
  フォームに既存値を読み込み、登録モードから編集モードへ切り替える（PUT /api/assets/{id}は
  API仕様書には元々定義済みだったが編集導線がStage6に未記載だったため2026-06-24の実装時に補完した）。
  論理削除（削除）は提供しない。廃棄はS16の退去時備品処理経由で行う。
-->
<template>
  <div>
    <!-- 区域1：一覧エリア -->
    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" border stripe :header-cell-style="LIST_TABLE_HEADER_STYLE">
        <el-table-column prop="id" label="備品ID" width="80" align="right" />
        <el-table-column prop="assetName" label="備品名称" min-width="140" />
        <el-table-column label="備品種別" width="120">
          <template #default="{ row }">{{ row.assetType || '-' }}</template>
        </el-table-column>
        <el-table-column label="現在の状態" width="100">
          <template #default="{ row }">
            <el-tag :type="ASSET_STATUS_TAG_TYPE[row.status]">{{ ASSET_STATUS_LABEL[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="現在の保管場所" min-width="140">
          <template #default="{ row }">{{ row.storageLocationName || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">編集</el-button>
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

    <!-- 区域2：登録フォームエリア -->
    <div class="form-page-card" style="margin-top: 16px">
      <h3>{{ isEdit ? '備品編集' : '備品新規登録' }}</h3>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 480px">
        <el-form-item label="備品名称" prop="assetName">
          <el-input v-model="form.assetName" placeholder="例：ベッド／机／椅子" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="備品種別" prop="assetType">
          <el-input v-model="form.assetType" placeholder="任意" maxlength="100" show-word-limit />
        </el-form-item>
      </el-form>

      <div class="form-actions">
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '更新' : '登録' }}
        </el-button>
        <el-button v-if="isEdit" @click="handleResetForm">キャンセル</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssetListApi, createAssetApi, updateAssetApi } from '@/api/asset'
import { ASSET_STATUS_LABEL, ASSET_STATUS_TAG_TYPE } from '@/utils/constants'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const formRef = ref(null)

const editingId = ref(null)
const isEdit = computed(() => editingId.value !== null)

const pageQuery = reactive({
  page: 1,
  size: 10
})

const form = reactive({
  assetName: '',
  assetType: ''
})

const rules = {
  assetName: [
    { required: true, message: '備品名称を入力してください', trigger: 'blur' },
    { max: 100, message: '100文字以内で入力してください', trigger: 'blur' }
  ],
  assetType: [{ max: 100, message: '100文字以内で入力してください', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getAssetListApi({ page: pageQuery.page, size: pageQuery.size })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleEdit(row) {
  editingId.value = row.id
  form.assetName = row.assetName
  form.assetType = row.assetType || ''
}

function handleResetForm() {
  editingId.value = null
  form.assetName = ''
  form.assetType = ''
  formRef.value?.clearValidate()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateAssetApi(editingId.value, { assetName: form.assetName, assetType: form.assetType })
      ElMessage.success('更新しました')
    } else {
      await createAssetApi({ assetName: form.assetName, assetType: form.assetType })
      ElMessage.success('登録しました')
    }
    handleResetForm()
    fetchList()
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchList()
})
</script>
