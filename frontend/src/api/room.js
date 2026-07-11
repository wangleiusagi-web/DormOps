/**
 * 部屋管理API（03_API仕様書.md「部屋管理」モジュールに対応）。
 */
import request from '@/utils/request'

/**
 * 部屋一覧取得（dormitoryId条件）。
 * @param {{page:number, size:number, dormitoryId?:number}} params
 */
export function getRoomListApi(params) {
  return request({
    url: '/api/rooms',
    method: 'get',
    params
  })
}

/** 部屋詳細取得 */
export function getRoomDetailApi(id) {
  return request({
    url: `/api/rooms/${id}`,
    method: 'get'
  })
}

/** 部屋新規登録 */
export function createRoomApi(data) {
  return request({
    url: '/api/rooms',
    method: 'post',
    data
  })
}

/** 部屋更新 */
export function updateRoomApi(id, data) {
  return request({
    url: `/api/rooms/${id}`,
    method: 'put',
    data
  })
}

/** 部屋論理削除 */
export function deleteRoomApi(id) {
  return request({
    url: `/api/rooms/${id}`,
    method: 'delete'
  })
}

/**
 * 空き室一覧取得（性別・エアコン・4区分状況フィルタ対応。2026-06-24、No.0040でincludeVacant/includeFull追加、
 * No.0045でS05と同じ4区分（includeVacant/includeOccupied/includeFull/includeOvercapacity）に分割。
 * 2026-06-25、No.0054で性別を単一選択（gender）からチェックボックス（includeMale/includeFemale）に変更、
 * エアコン条件（includeAirconYes/includeAirconNo）を追加）。
 * @param {{dormitoryId?:number, includeMale?:boolean, includeFemale?:boolean, includeAirconYes?:boolean, includeAirconNo?:boolean, includeVacant?:boolean, includeOccupied?:boolean, includeFull?:boolean, includeOvercapacity?:boolean}} params
 */
export function getVacantRoomsApi(params) {
  return request({
    url: '/api/rooms/vacancies',
    method: 'get',
    params
  })
}
