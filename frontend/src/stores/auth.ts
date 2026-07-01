import { defineStore } from 'pinia'
import * as authApi from '../api/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as authApi.AuthUser | null,
    token: localStorage.getItem('accessToken'),
  }),
  actions: {
    async login(email: string, password: string) {
      const data = await authApi.login(email, password)
      this.token = data.accessToken
      this.user = data.user
      localStorage.setItem('accessToken', data.accessToken)
    },
    async signup(email: string, password: string, nickname: string) {
      const data = await authApi.signup(email, password, nickname)
      this.token = data.accessToken
      this.user = data.user
      localStorage.setItem('accessToken', data.accessToken)
    },
    async loadMe() {
      if (!this.token) return null
      this.user = await authApi.me()
      return this.user
    },
    logout() {
      this.user = null
      this.token = null
      localStorage.removeItem('accessToken')
    },
  },
})
