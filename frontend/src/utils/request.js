/**
 * Axiosグローバル封装。
 * - baseURLはバックエンド（http://127.0.0.1:8081）に直接向ける。
 * - リクエストインターセプターでAuthorizationヘッダー（Bearer {token}）を自動付与する。
 * - レスポンスインターセプターで統一レスポンス形式 {code, msg, data} を解釈する。
 *   バックエンドはHTTPステータスを常に200で返す設計のため、成否判定は必ず response.data.code で行う。
 * - code === 200 の場合のみ resolve(response.data) を返す（呼び出し側は data.data を参照する想定）。
 * - code === 401 の場合は認証エラーとして共通処理（トークン破棄＋ログイン画面遷移）を行う。
 * - その他の code（400・500等）は共通エラーメッセージ通知を表示してreject する。
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { RESULT_CODE } from '@/utils/constants'
import { getToken, clearAuth } from '@/utils/auth'

const service = axios.create({
  baseURL: 'http://127.0.0.1:8081',
  timeout: 15000
})

// 401共通処理の多重発火を防ぐためのフラグ（複数APIが同時に401を返した場合でも遷移は1回のみ）
let isRedirectingToLogin = false

/**
 * リクエストインターセプター：Authorizationヘッダーの自動付与。
 */
service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

/**
 * レスポンスインターセプター：統一レスポンス形式の解釈とエラーハンドリング。
 */
service.interceptors.response.use(
  (response) => {
    const result = response.data

    // ファイルダウンロード等、Blob形式のレスポンスはそのまま返却する
    if (response.config.responseType === 'blob') {
      return response
    }

    if (result.code === RESULT_CODE.SUCCESS) {
      return result
    }

    if (result.code === RESULT_CODE.UNAUTHORIZED) {
      handleUnauthorized(result.msg)
      return Promise.reject(new Error(result.msg || '認証エラーが発生しました'))
    }

    // 業務エラー（400）・サーバーエラー（500）は共通でメッセージ通知する
    ElMessage.error(result.msg || 'エラーが発生しました')
    return Promise.reject(new Error(result.msg || 'エラーが発生しました'))
  },
  (error) => {
    // ネットワーク異常・タイムアウト等、HTTP通信自体が失敗した場合
    ElMessage.error('サーバーとの通信に失敗しました。しばらくしてから再度お試しください')
    return Promise.reject(error)
  }
)

/**
 * 認証エラー時の共通処理：トークン破棄＋ログイン画面へのリダイレクト。
 */
function handleUnauthorized(msg) {
  clearAuth()
  if (!isRedirectingToLogin) {
    isRedirectingToLogin = true
    ElMessage.error(msg || 'ログインの有効期限が切れました。再度ログインしてください')
    router.push('/login').finally(() => {
      isRedirectingToLogin = false
    })
  }
}

export default service
