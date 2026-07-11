/**
 * 入退寮管理API（03_API仕様書.md「入退寮管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 入居履歴一覧取得。
 * @param {{page:number, size:number, employeeId?:number, dormitoryId?:number, status?:number}} params
 *   status: 0=在寮中（moveOutDate IS NULL）, 1=退寮済（moveOutDate IS NOT NULL）。省略時は全件（2026-06-23追加）
 */
export function getOccupancyHistoryListApi(params) {
  return request({
    url: '/api/occupancy-histories',
    method: 'get',
    params
  })
}

/**
 * 入居履歴詳細取得（2026-06-23追加。S11の対象表示に使用）。
 * @param {number} id 入居履歴ID
 */
export function getOccupancyHistoryDetailApi(id) {
  return request({
    url: `/api/occupancy-histories/${id}`,
    method: 'get'
  })
}

/**
 * 入寮登録（業務制約検証含む）。
 * @param {{employeeId:number, roomId:number, moveInDate:string}} data
 */
export function createOccupancyHistoryApi(data) {
  return request({
    url: '/api/occupancy-histories',
    method: 'post',
    data
  })
}

/**
 * 退寮確定。
 * @param {number} id 入居履歴ID
 * @param {{moveOutDate:string, moveOutReason?:string}} data
 */
export function checkoutOccupancyHistoryApi(id, data) {
  return request({
    url: `/api/occupancy-histories/${id}/checkout`,
    method: 'put',
    data
  })
}

/**
 * 長期利用者一覧取得。
 * @param {{thresholdYears?:number}} params
 */
export function getLongTermResidentsApi(params) {
  return request({
    url: '/api/occupancy-histories/long-term-residents',
    method: 'get',
    params
  })
}

/**
 * 当月の応収寮費合計取得（ライブ集計、確定済みrent_feeには依存しない。2026-06-24、No.0043で追加）。
 */
export function getMonthlyReceivableAmountApi() {
  return request({
    url: '/api/occupancy-histories/monthly-receivable-amount',
    method: 'get'
  })
}

/**
 * 当月の応収寮費・入居者区分別内訳取得（S02ダッシュボード円グラフ用、2026-06-27追加）。
 * @returns {Array<{employeeType:number, amount:number}>}
 */
export function getMonthlyReceivableBreakdownApi() {
  return request({
    url: '/api/occupancy-histories/monthly-receivable-breakdown',
    method: 'get'
  })
}
