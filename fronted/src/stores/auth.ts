import { ref } from 'vue'
import { defineStore } from 'pinia'
import * as api from '@/api/auth'
import { useProfileStore } from './profile'
import type { SessionUser } from '@/types/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<SessionUser | null>(null)
  const registeredUsername = ref('')
  const loginNotice = ref<{ username: string; message: string } | null>(null)

  async function restoreSession() {
    try {
      user.value = await api.getSession()
    } catch {
      // 本地服务启动期间也允许打开登录和注册页。
      user.value = null
    }
  }

  async function signIn(identifier: string, password: string) {
    user.value = await api.login(identifier, password)
    useProfileStore().$reset()
  }

  async function signOut() {
    await api.logout()
    clearSession()
  }

  function clearSession(message?: string) {
    loginNotice.value = message ? { username: user.value?.username || '', message } : null
    useProfileStore().$reset()
    user.value = null
  }

  return { user, registeredUsername, loginNotice, restoreSession, signIn, signOut, clearSession }
})
