/**
 * 寮管理API（03_API仕様書.md「寮管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 寮一覧取得（検索・ページング）。
 * @param {{page:number, size:number, dormitoryName?:string, dormitoryType?:number}} params
 */
export function getDormitoryListApi(params) {
  return request({
    url: '/api/dormitories',
    method: 'get',
    params
  })
}

/** 寮詳細取得 */
export function getDormitoryDetailApi(id) {
  return request({
    url: `/api/dormitories/${id}`,
    method: 'get'
  })
}

/** 寮新規登録 */
export function createDormitoryApi(data) {
  return request({
    url: '/api/dormitories',
    method: 'post',
    data
  })
}

/** 寮更新 */
export function updateDormitoryApi(id, data) {
  return request({
    url: `/api/dormitories/${id}`,
    method: 'put',
    data
  })
}

/** 寮論理削除 */
export function deleteDormitoryApi(id) {
  return request({
    url: `/api/dormitories/${id}`,
    method: 'delete'
  })
}
