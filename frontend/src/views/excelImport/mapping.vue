<!--
  S19 Excel取込画面（マッピング・検証、/excel-import/mapping?batchId=xxx）
  対応API：POST /api/excel-imports/{batchId}/mapping
  バリデーション：04_画面詳細設計書.md S19に対応（表示のみ、編集不可）

  マッピング確認エリアは05_Excel取込詳細仕様書.md 1.1節で確定済みの固定列マッピングを
  そのまま表示するだけの静的テーブルであり、APIから取得するものではない（2026-06-25修正。
  実ファイル調査の結果、ヘッダー文字列に重複・未使用列があるため、動的な列対応設定機能は
  提供しないことが確定した。Stage6_プロトタイプ設計書.md S19参照）。
-->
<template>
  <div class="table-area mapping-page">
    <h3>Excel取込（マッピング・検証）</h3>

    <!-- 区域1：マッピング確認エリア -->
    <el-table :data="mappingRows" border :header-cell-style="headerStyle" style="margin-top: 16px">
      <el-table-column prop="excelColumn" label="Excel列名" width="220" />
      <el-table-column prop="systemField" label="対応するシステム項目" />
    </el-table>

    <!-- 区域2：アクションエリア -->
    <div class="form-actions">
      <el-button type="primary" :loading="validating" @click="handleValidate">検証を実行</el-button>
      <el-button @click="handleCancel">キャンセル</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { validateExcelImportApi } from '@/api/excelImport'
import { LIST_TABLE_HEADER_STYLE } from '@/utils/tableStyle'

const route = useRoute()
const router = useRouter()
const batchId = route.query.batchId

const headerStyle = () => LIST_TABLE_HEADER_STYLE
const validating = ref(false)

const mappingRows = [
  { excelColumn: '寮名称／住所／郵便番号（結合セル）', systemField: '寮名称・住所' },
  { excelColumn: '氏名', systemField: '氏名' },
  { excelColumn: '所属', systemField: '入居者区分の判定材料' },
  { excelColumn: '事業部', systemField: '事業部' },
  { excelColumn: '部屋詳細', systemField: '部屋名称' },
  { excelColumn: 'エアコン', systemField: 'エアコン設置有無' },
  { excelColumn: '寮費(6月以降)', systemField: '日額基準料金' },
  { excelColumn: 'Mobile phone', systemField: '電話番号' },
  { excelColumn: 'Mail Address', systemField: 'メールアドレス' },
  { excelColumn: '来日日', systemField: '赴任日' },
  { excelColumn: '入寮日（現在の部屋への入寮日）', systemField: '入寮日' },
  { excelColumn: '退寮日', systemField: '退寮日' },
  { excelColumn: '初めて寮を使用した入寮日', systemField: '初めて入寮日' }
]

async function handleValidate() {
  if (!batchId) {
    ElMessage.warning('アップロード情報が見つかりません。S18からやり直してください')
    router.push('/excel-import/upload')
    return
  }
  validating.value = true
  try {
    const res = await validateExcelImportApi(batchId)
    const result = res.data
    if (result.valid) {
      ElMessage.success(`検証が完了しました（寮${result.blockCount}件、部屋${result.roomRowCount}件）`)
      router.push({ path: '/excel-import/preview', query: { batchId } })
    } else {
      ElMessage.warning(`${result.errorCount}件のエラーが見つかりました`)
      router.push({ path: '/excel-import/errors', query: { batchId } })
    }
  } finally {
    validating.value = false
  }
}

function handleCancel() {
  router.push('/menu')
}
</script>

<style scoped>
.mapping-page {
  max-width: 900px;
}
</style>
