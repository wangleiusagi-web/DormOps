/**
 * Excel取込API（03_API仕様書.md「Excel取込（アップロード〜確定）」に対応）。
 */
import request from '@/utils/request'

/**
 * Excelファイルをアップロードする。
 * @param {File} file
 */
export function uploadExcelImportApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/excel-imports/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 検証実行（列対応は固定マッピングを適用するため、リクエストボディは不要）。
 * @param {number} batchId
 */
export function validateExcelImportApi(batchId) {
  return request({
    url: `/api/excel-imports/${batchId}/mapping`,
    method: 'post'
  })
}

/**
 * 取込エラー一覧取得。
 * @param {number} batchId
 */
export function getExcelImportErrorsApi(batchId) {
  return request({
    url: `/api/excel-imports/${batchId}/errors`,
    method: 'get'
  })
}

/**
 * プレビュー取得。
 * @param {number} batchId
 */
export function getExcelImportPreviewApi(batchId) {
  return request({
    url: `/api/excel-imports/${batchId}/preview`,
    method: 'get'
  })
}

/**
 * 確定取込。
 * @param {number} batchId
 * @param {{dormitoryTypeAssignments:Array, moveOutNullDecisions?:Array}} data
 */
export function confirmExcelImportApi(batchId, data) {
  return request({
    url: `/api/excel-imports/${batchId}/confirm`,
    method: 'post',
    data
  })
}
