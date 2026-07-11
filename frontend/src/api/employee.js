/**
 * 入居者管理API（03_API仕様書.md「入居者管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 入居者一覧取得。
 * @param {{page:number, size:number, employeeName?:string, employeeType?:number, gender?:number, occupancyStatus?:number}} params
 *   occupancyStatus: 0=在寮中, 1=未入居・退寮済。省略時は全件（2026-06-23、06_課題一覧.md No.30で追加）
 *   employeeNo（社員ID）は検索条件として未対応（2026-06-23時点）
 */
export function getEmployeeListApi(params) {
  return request({
    url: '/api/employees',
    method: 'get',
    params
  })
}

/** 入居者詳細取得 */
export function getEmployeeDetailApi(id) {
  return request({
    url: `/api/employees/${id}`,
    method: 'get'
  })
}

/** 入居者新規登録 */
export function createEmployeeApi(data) {
  return request({
    url: '/api/employees',
    method: 'post',
    data
  })
}

/** 入居者更新 */
export function updateEmployeeApi(id, data) {
  return request({
    url: `/api/employees/${id}`,
    method: 'put',
    data
  })
}

/** 入居者論理削除 */
export function deleteEmployeeApi(id) {
  return request({
    url: `/api/employees/${id}`,
    method: 'delete'
  })
}
