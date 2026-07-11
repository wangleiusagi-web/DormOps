/**
 * ユーザー（ログイン状態）ストアモジュール。
 * トークン・ログイン者氏名の状態管理と、ログイン／ログアウトの業務処理を担う。
 */
import { defineStore } from 'pinia'
import { loginApi, logoutApi } from '@/api/auth'
import { getToken, setToken, getDisplayName, setDisplayName, clearAuth } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    displayName: getDisplayName()
  }),

  getters: {
    isLoggedIn: (state) => !!state.token
  },

  actions: {
    /**
     * ログイン処理。成功時はトークン・氏名をstateとlocalStorageの両方に保存する。
     * @param {{loginId:string, password:string}} loginForm
     */
    async login(loginForm) {
      const res = await loginApi(loginForm)
      const { token, displayName } = res.data
      this.token = token
      this.displayName = displayName
      setToken(token)
      setDisplayName(displayName)
      return res
    },

    /**
     * ログアウト処理。サーバー側のブラックリスト登録後、クライアント側の認証情報も破棄する。
     * APIエラー時もクライアント側の状態は確実にクリアする。
     */
    async logout() {
      try {
        await logoutApi()
      } finally {
        this.token = ''
        this.displayName = ''
        clearAuth()
      }
    },

    /** ルーティングガード等から認証状態を強制クリアする場合に使用 */
    resetState() {
      this.token = ''
      this.displayName = ''
      clearAuth()
    }
  }
})
