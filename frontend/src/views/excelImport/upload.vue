<!--
  S18 Excel取込画面（アップロード、/excel-import/upload）
  対応API：POST /api/excel-imports/upload
  バリデーション：04_画面詳細設計書.md S18に対応
    - ファイル：必須、拡張子.xlsxのみ

  アップロード成功後はbatchIdをクエリパラメータでS19（マッピング・検証）へ渡す
  （05_Excel取込詳細仕様書.md・03_API仕様書.mdの5段階API構成に対応。各画面はbatchIdを
  クエリパラメータで受け渡す。Stage6プロトタイプ設計書のパス自体に:batchIdは含まれないため）。
-->
<template>
  <div class="form-page-card">
    <h3>Excel取込（アップロード）</h3>
    <p class="upload-description">
      既存運用Excel（寮割表、寮単位のブロックが繰り返される形式）をアップロードします。
    </p>

    <!-- 区域1：ファイル選択エリア -->
    <div class="upload-area">
      <el-button @click="triggerFileSelect">ファイルを選択</el-button>
      <input
        ref="fileInputRef"
        type="file"
        accept=".xlsx"
        style="display: none"
        @change="handleFileChange"
      />
      <span class="selected-file-name">{{ selectedFile ? selectedFile.name : '未選択' }}</span>
    </div>

    <!-- 区域2：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" :loading="uploading" @click="handleUpload">アップロードして次へ</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { uploadExcelImportApi } from '@/api/excelImport'

const router = useRouter()

const fileInputRef = ref(null)
const selectedFile = ref(null)
const uploading = ref(false)

function triggerFileSelect() {
  fileInputRef.value.click()
}

function handleFileChange(event) {
  const file = event.target.files[0]
  if (!file) return
  if (!file.name.toLowerCase().endsWith('.xlsx')) {
    ElMessage.warning('.xlsx形式のファイルを選択してください')
    event.target.value = ''
    return
  }
  selectedFile.value = file
}

async function handleUpload() {
  if (!selectedFile.value) {
    ElMessage.warning('.xlsx形式のファイルを選択してください')
    return
  }
  uploading.value = true
  try {
    const res = await uploadExcelImportApi(selectedFile.value)
    ElMessage.success('アップロードに成功しました')
    router.push({ path: '/excel-import/mapping', query: { batchId: res.data.batchId } })
  } finally {
    uploading.value = false
  }
}

function handleCancel() {
  router.push('/menu')
}
</script>

<style scoped>
.upload-description {
  color: #606266;
  margin-bottom: 20px;
}

.upload-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

.selected-file-name {
  color: #606266;
}
</style>
