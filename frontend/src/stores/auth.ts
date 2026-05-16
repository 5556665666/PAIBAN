import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'
import type { LoginRequest, CurrentUserResponse } from '@/api/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<CurrentUserResponse | null>(
    localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null
  )

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  async function login(data: LoginRequest) {
    const res = await authApi.login(data)
    token.value = res.data.accessToken
    localStorage.setItem('token', res.data.accessToken)
    user.value = {
      id: res.data.user.id,
      username: res.data.user.username,
      role: res.data.user.role,
      employeeId: res.data.user.employeeId,
      employeeName: null,
      employeeNo: null
    }
    localStorage.setItem('user', JSON.stringify(user.value))
    try {
      await fetchCurrentUser()
    } catch {}
  }

  async function fetchCurrentUser() {
    const res = await authApi.getCurrentUser()
    user.value = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLoggedIn, isAdmin, login, fetchCurrentUser, logout }
})