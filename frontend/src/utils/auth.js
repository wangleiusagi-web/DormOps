/**
 * 認証情報（JWTトークン・ログイン者氏名）のローカルストレージ操作ユーティリティ。
 * Axiosのリクエストインターセプター・ルーティングガードの両方から参照される。
 */

const TOKEN_KEY = 'dormops_token'
const DISPLAY_NAME_KEY = 'dormops_display_name'

/** トークンを取得する */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

/** トークンを保存する */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/** トークンを破棄する */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/** ログイン者氏名を取得する */
export function getDisplayName() {
  return localStorage.getItem(DISPLAY_NAME_KEY) || ''
}

/** ログイン者氏名を保存する */
export function setDisplayName(displayName) {
  localStorage.setItem(DISPLAY_NAME_KEY, displayName)
}

/** ログイン者氏名を破棄する */
export function removeDisplayName() {
  localStorage.removeItem(DISPLAY_NAME_KEY)
}

/** ログイン状態を判定する（トークンの有無のみで判定。有効期限切れはAPI呼び出し時の401で検知する） */
export function isLoggedIn() {
  return !!getToken()
}

/** ログアウト時の認証情報一括クリア */
export function clearAuth() {
  removeToken()
  removeDisplayName()
}
