/**
 * 寮費管理API（03_API仕様書.md「寮費管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 寮費一覧取得（対象年月条件、ページングなし）。2026-06-25、06_課題一覧.md No.0059で
 * `targetYearMonth`から`fromYearMonth`/`toYearMonth`の範囲指定に変更。
 * @param {{fromYearMonth?:string, toYearMonth?:string}} params
 */
export function getRentFeeListApi(params) {
  return request({
    url: '/api/rent-fees',
    method: 'get',
    params
  })
}

/**
 * 寮費一括算定。
 * @param {{targetYearMonth:string}} data
 */
export function calculateRentFeesApi(data) {
  return request({
    url: '/api/rent-fees/calculate',
    method: 'post',
    data
  })
}

/**
 * 寮費確定（複数ID一括）。
 * @param {{rentFeeIds:number[]}} data
 */
export function confirmRentFeesApi(data) {
  return request({
    url: '/api/rent-fees/confirm',
    method: 'put',
    data
  })
}

/** 寮費確定解除 */
export function unlockRentFeeApi(id) {
  return request({
    url: `/api/rent-fees/${id}/unlock`,
    method: 'put'
  })
}
