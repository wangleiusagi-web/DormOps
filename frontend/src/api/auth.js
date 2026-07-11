/**
 * 認証関連API（03_API仕様書.md「ログイン」「ログアウト」に対応）。
 */
import request from '@/utils/request'

/**
 * ログイン。
 * @param {{loginId: string, password: string}} data
 * @returns {Promise} data.token, data.displayName
 */
export function loginApi(data) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

/**
 * ログアウト。Authorizationヘッダーはrequest.jsのインターセプターで自動付与される。
 */
export function logoutApi() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}
