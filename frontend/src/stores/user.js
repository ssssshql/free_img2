import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getMe, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.role || '')
  const status = computed(() => userInfo.value?.status ?? -1)
  const isAdmin = computed(() => role.value === 'admin')

  async function login(username, password, turnstileToken) {
    const data = { username, password }
    if (turnstileToken) data.turnstileToken = turnstileToken
    const res = await loginApi(data)
    token.value = res.data.token
    localStorage.setItem('token', res.data.token)
    await fetchUser()
    return res
  }

  async function register(username, password, inviteCode, turnstileToken) {
    const data = { username, password }
    if (inviteCode) data.inviteCode = inviteCode
    if (turnstileToken) data.turnstileToken = turnstileToken
    return await registerApi(data)
  }

  async function fetchUser() {
    if (!token.value) return
    try {
      const res = await getMe()
      userInfo.value = res.data
    } catch (e) {
      if (e.response?.status === 401 || e.message?.includes('登录已失效')) {
        clearAuth()
      }
    }
  }

  function clearAuth() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  async function logout() {
    try { await logoutApi() } catch {}
    clearAuth()
  }

  return { token, userInfo, isLoggedIn, role, status, isAdmin, login, register, fetchUser, clearAuth, logout }
})
