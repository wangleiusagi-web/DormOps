<!--
  S20 Excel取込画面（エラー一覧、/excel-import/errors?batchId=xxx）
  対応API：GET /api/excel-imports/{batchId}/errors
  バリデーション：04_画面詳細設計書.md S20に対応（表示のみ）

  E001〜E003／E006のいずれもブロッキングエラーであり、警告のみの区分は存在しない
  （2026-06-25、06_課題一覧.md No.0049でE004を廃止。2026-06-25、No.0051でE005を廃止。
  いずれも不整合自体が無くなったため廃止）。
-->
<template>
  <div class="table-area">
    <h3>Excel取込（エラー一覧）</h3>

    <!-- 区域1：エラー一覧エリア -->
    <el-table v-loading="loading" :data="errorList" border :header-cell-style="headerStyle" style="margin-top: 16px">
      <el-table-column prop="excelRowNumber" label="行番号" width="100" align="center" />
      <el-table-column label="エラーコード" width="120" align="center">
        <template #default="{ row }">
          <el-tag type="danger">{{ row.errorCode }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fieldName" label="項目名" width="220" />
      <el-table-column prop="errorMessage" label="エラー内容" />
    </el-table>

    <!-- 区域2：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" @click="handleReupload">Excelを修正して再アップロード</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getExcelImportErrorsApi } from '@/api/excelImport'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const route = useRoute()
const router = useRouter()
const batchId = route.query.batchId

const headerStyle = () => LIST_TABLE_HEADER_STYLE
const loading = ref(false)
const errorList = ref([])

async function fetchErrors() {
  if (!batchId) {
    ElMessage.warning('アップロード情報が見つかりません。S18からやり直してください')
    router.push('/excel-import/upload')
    return
  }
  loading.value = true
  try {
    const res = await getExcelImportErrorsApi(batchId)
    errorList.value = res.data.list
  } finally {
    loading.value = false
  }
}

function handleReupload() {
  router.push('/excel-import/upload')
}

function handleCancel() {
  router.push('/menu')
}

onMounted(() => {
  fetchErrors()
})
</script>
