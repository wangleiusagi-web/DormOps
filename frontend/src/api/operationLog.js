/**
 * 操作ログAPI（03_API仕様書.md「操作ログ」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 操作ログ一覧取得。
 * @param {{page:number, size:number, operationType?:number, startDate?:string, endDate?:string}} params
 *   startDate／endDate: yyyy-MM-dd形式。createdAtの範囲検索（2026-06-23追加）
 */
export function getOperationLogListApi(params) {
  return request({
    url: '/api/operation-logs',
    method: 'get',
    params
  })
}
