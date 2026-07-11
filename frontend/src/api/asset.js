/**
 * 備品管理API（03_API仕様書.md「備品管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 備品一覧取得（検索・ページング）。
 * @param {{page:number, size:number, status?:number, storageLocationId?:number}} params
 */
export function getAssetListApi(params) {
  return request({
    url: '/api/assets',
    method: 'get',
    params
  })
}

/** 備品新規登録 */
export function createAssetApi(data) {
  return request({
    url: '/api/assets',
    method: 'post',
    data
  })
}

/**
 * 備品更新（名称・種別の編集、保管場所の変更の両方で使用）。
 * @param {{assetName:string, assetType?:string, storageLocationId?:number}} data
 */
export function updateAssetApi(id, data) {
  return request({
    url: `/api/assets/${id}`,
    method: 'put',
    data
  })
}
