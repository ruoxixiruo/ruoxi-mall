import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '@/api/user'
import type { UserVO } from '@/types'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token'))
  const profile = ref<UserVO | null>(null)
  const needResetPassword = ref(false)
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => profile.value?.role === 1)

  async function login(username: string, password: string) {
    const res: any = await userApi.login({ username, password })
    token.value = res.data.token
    needResetPassword.value = res.data.needResetPassword === true
    localStorage.setItem('token', res.data.token)
    await fetchProfile()
  }

  async function fetchProfile() {
    const res: any = await userApi.getProfile()
    profile.value = res.data
  }

  async function changePassword(newPassword: string) {
    await userApi.changePassword(newPassword)
    needResetPassword.value = false
  }

  function logout() {
    token.value = null
    profile.value = null
    needResetPassword.value = false
    localStorage.removeItem('token')
  }

  return { token, profile, isLoggedIn, isAdmin, needResetPassword, login, fetchProfile, changePassword, logout }
})
