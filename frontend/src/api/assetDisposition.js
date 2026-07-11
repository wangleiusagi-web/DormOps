/**
 * 退去時備品処理API（03_API仕様書.md「備品管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 退去時備品処理状況取得。
 * @param {{occupancyHistoryId?:number}} params
 */
export function getAssetDispositionListApi(params) {
  return request({
    url: '/api/asset-dispositions',
    method: 'get',
    params
  })
}

/**
 * 備品処理登録。
 * @param {{occupancyHistoryId:number, items:Array<{assetId:number, dispositionType:number, storageLocationId?:number, remark?:string}>}} data
 */
export function registerAssetDispositionsApi(data) {
  return request({
    url: '/api/asset-dispositions',
    method: 'post',
    data
  })
}
