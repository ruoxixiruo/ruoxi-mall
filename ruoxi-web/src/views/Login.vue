<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const showResetModal = ref(false)
const newPassword = ref('')
const confirmPassword = ref('')
const resetError = ref('')
const resetLoading = ref(false)

async function onSubmit() {
  if (!username.value || !password.value) { error.value = '请填写用户名和密码'; return }
  loading.value = true; error.value = ''
  try {
    await user.login(username.value, password.value)
    if (user.needResetPassword) {
      showResetModal.value = true
    } else {
      router.push((route.query.redirect as string) || '/')
    }
  } catch (e: any) {
    error.value = e.message || '登录失败'
  } finally { loading.value = false }
}

async function doChangePassword() {
  if (!newPassword.value || newPassword.value.length < 3) { resetError.value = '密码至少3位'; return }
  if (newPassword.value !== confirmPassword.value) { resetError.value = '两次密码不一致'; return }
  resetLoading.value = true; resetError.value = ''
  try {
    await user.changePassword(newPassword.value)
    showResetModal.value = false
    router.push((route.query.redirect as string) || '/')
  } catch (e: any) {
    resetError.value = e.message || '修改失败'
  } finally { resetLoading.value = false }
}
</script>

<template>
  <div class="auth-page">
    <form v-if="!showResetModal" class="auth-card" @submit.prevent="onSubmit">
      <h1>登录 Ruoxi Mall</h1>
      <div v-if="error" class="error-msg">{{ error }}</div>
      <input v-model="username" placeholder="用户名" autocomplete="username" />
      <input v-model="password" type="password" placeholder="密码" autocomplete="current-password" />
      <button class="btn btn-primary" :disabled="loading" style="width:100%;padding:12px">
        {{ loading ? '登录中...' : '登录' }}
      </button>
      <p class="switch-link">还没有账号？<router-link to="/register">立即注册</router-link></p>
    </form>

    <form v-else class="auth-card" @submit.prevent="doChangePassword">
      <h1>修改密码</h1>
      <p style="text-align:center;font-size:0.85rem;color:var(--text-secondary);margin-bottom:16px">您使用的是默认密码，请修改后再进入系统</p>
      <div v-if="resetError" class="error-msg">{{ resetError }}</div>
      <input v-model="newPassword" type="password" placeholder="新密码（至少3位）" autocomplete="new-password" />
      <input v-model="confirmPassword" type="password" placeholder="确认密码" autocomplete="new-password" />
      <button class="btn btn-primary" :disabled="resetLoading" style="width:100%;padding:12px">
        {{ resetLoading ? '修改中...' : '确认修改' }}
      </button>
    </form>
  </div>
</template>

<style scoped>
.auth-page { display: flex; justify-content: center; padding-top: 80px; }
.auth-card {
  width: 100%; max-width: 380px; background: #fff; padding: 36px 28px;
  border-radius: var(--radius-lg); box-shadow: var(--shadow-lg);
}
.auth-card h1 { text-align: center; font-size: 1.3rem; margin-bottom: 24px; }
.auth-card input {
  width: 100%; padding: 11px 14px; border: 1px solid var(--border-dark);
  border-radius: var(--radius); font-size: 0.9rem; outline: none; margin-bottom: 14px;
  transition: border-color 0.2s;
}
.auth-card input:focus { border-color: var(--primary); }
.error-msg {
  background: rgba(255,71,87,0.08); color: var(--primary);
  padding: 10px 14px; border-radius: var(--radius-sm); margin-bottom: 14px;
  font-size: 0.88rem;
}
.switch-link { text-align: center; margin-top: 16px; font-size: 0.88rem; color: var(--text-secondary); }
.switch-link a { color: var(--primary); font-weight: 500; }
</style>
