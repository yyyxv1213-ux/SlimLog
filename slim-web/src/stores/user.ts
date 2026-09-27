import { defineStore } from 'pinia'
import { ElNotification } from 'element-plus'
import type { TokenResponse, UserInfo } from '@/types'
import { getTokenExpireAt, isTokenExpired } from '@/utils/token'

const TOKEN_KEY = 'slim_access_token'
const REFRESH_KEY = 'slim_refresh_token'
const USER_KEY = 'slim_user_info'

/** 过期前提前 1 分钟预警 */
const WARN_BEFORE_MS = 60_000

function readUserInfo(): UserInfo | null {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? (JSON.parse(raw) as UserInfo) : null
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    accessToken: localStorage.getItem(TOKEN_KEY) || '',
    refreshToken: localStorage.getItem(REFRESH_KEY) || '',
    userInfo: readUserInfo()
  }),
  getters: {
    isLogin: (state) => !!state.accessToken,
    isAdmin: (state) => !!state.userInfo && state.userInfo.roles.includes('ADMIN')
  },
  actions: {
    setLogin(res: TokenResponse) {
      this.accessToken = res.accessToken
      this.refreshToken = res.refreshToken
      this.userInfo = res.userInfo
      localStorage.setItem(TOKEN_KEY, res.accessToken)
      localStorage.setItem(REFRESH_KEY, res.refreshToken)
      localStorage.setItem(USER_KEY, JSON.stringify(res.userInfo))
      this.startExpiryWatch()
    },

    /** 静默刷新后同步令牌 */
    syncTokens(accessToken: string, refreshToken: string, userInfo?: UserInfo) {
      this.accessToken = accessToken
      this.refreshToken = refreshToken
      if (userInfo) {
        this.userInfo = userInfo
        localStorage.setItem(USER_KEY, JSON.stringify(userInfo))
      }
      localStorage.setItem(TOKEN_KEY, accessToken)
      localStorage.setItem(REFRESH_KEY, refreshToken)
      this.startExpiryWatch()
    },

    /** 启动过期监听：临期预警 + 到期自动登出 */
    startExpiryWatch() {
      stopTimers()
      const expireAt = getTokenExpireAt(this.accessToken)
      if (expireAt === null) return
      const ttl = expireAt - Date.now()
      if (ttl <= 0) {
        this.sessionExpired()
        return
      }
      if (ttl > WARN_BEFORE_MS) {
        const warnTimer = window.setTimeout(() => {
          ElNotification.warning({
            title: '登录即将过期',
            message: '登录状态将在 1 分钟后过期。',
            duration: WARN_BEFORE_MS
          })
        }, ttl - WARN_BEFORE_MS)
        timers.push(warnTimer)
      }
      const expireTimer = window.setTimeout(() => this.sessionExpired(), ttl)
      timers.push(expireTimer)
    },

    sessionExpired(message = '登录已过期，请重新登录') {
      this.clear()
      ElNotification.error({ title: '登录已过期', message, duration: 4000 })
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    },

    initSession() {
      if (!this.accessToken) return
      if (isTokenExpired(this.accessToken)) {
        this.sessionExpired()
      } else {
        this.startExpiryWatch()
      }
    },

    clear() {
      stopTimers()
      this.accessToken = ''
      this.refreshToken = ''
      this.userInfo = null
      Object.keys(localStorage)
        .filter((key) => key.startsWith('slim_'))
        .forEach((key) => localStorage.removeItem(key))
    },

    async logout() {
      if (this.accessToken) {
        try {
          const { logoutApi } = await import('@/api/auth')
          await logoutApi()
        } catch {
          // 注销接口失败不阻塞本地登出
        }
      }
      this.clear()
    }
  }
})

const timers: number[] = []

function stopTimers() {
  timers.splice(0).forEach((timer) => window.clearTimeout(timer))
}
