/**
 * 寮コスト管理API（03_API仕様書.md「寮コスト管理」モジュールに対応）。
 * 2026-06-24、06_課題一覧.md No.0048で追加。
 */
import request from '@/utils/request'

/**
 * 寮コスト一覧取得（検索・ページング）。2026-06-25、06_課題一覧.md No.0056で`targetYearMonth`から
 * `fromYearMonth`/`toYearMonth`の範囲指定に変更。`dormitoryId`はS23検索条件からは削除されたが
 * （No.0055）、S24新規登録画面で選択中の寮の直近の寮コストを取得する目的（`size:1`と併用）で
 * 引き続き使用するため、APIとしては維持する。
 * @param {{page:number, size:number, dormitoryId?:number, fromYearMonth?:string, toYearMonth?:string}} params
 */
export function getDormitoryCostListApi(params) {
  return request({
    url: '/api/dormitory-costs',
    method: 'get',
    params
  })
}

/** 寮コスト詳細取得 */
export function getDormitoryCostDetailApi(id) {
  return request({
    url: `/api/dormitory-costs/${id}`,
    method: 'get'
  })
}

/** 寮コスト新規登録 */
export function createDormitoryCostApi(data) {
  return request({
    url: '/api/dormitory-costs',
    method: 'post',
    data
  })
}

/** 寮コスト更新（寮・対象年月は変更不可） */
export function updateDormitoryCostApi(id, data) {
  return request({
    url: `/api/dormitory-costs/${id}`,
    method: 'put',
    data
  })
}

/** 寮コスト論理削除 */
export function deleteDormitoryCostApi(id) {
  return request({
    url: `/api/dormitory-costs/${id}`,
    method: 'delete'
  })
}

/** 当月の全寮の合計金額取得（S02ダッシュボードKPI「当月の寮の総コスト」用） */
export function getMonthlyTotalAmountApi() {
  return request({
    url: '/api/dormitory-costs/monthly-total-amount',
    method: 'get'
  })
}
