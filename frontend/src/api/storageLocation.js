/**
 * 保管場所管理API（03_API仕様書.md「備品管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 保管場所一覧取得（検索・ページング）。
 * @param {{page:number, size:number, locationName?:string}} params
 */
export function getStorageLocationListApi(params) {
  return request({
    url: '/api/storage-locations',
    method: 'get',
    params
  })
}

/** 保管場所新規登録 */
export function createStorageLocationApi(data) {
  return request({
    url: '/api/storage-locations',
    method: 'post',
    data
  })
}

/** 保管場所更新 */
export function updateStorageLocationApi(id, data) {
  return request({
    url: `/api/storage-locations/${id}`,
    method: 'put',
    data
  })
}
