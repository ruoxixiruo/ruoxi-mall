<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@/api/user'

const router = useRouter()
const username = ref(''); const password = ref(''); const email = ref('')
const error = ref(''); const loading = ref(false)

async function onSubmit() {
  if (!username.value || !password.value) { error.value = '请填写用户名和密码'; return }
  loading.value = true; error.value = ''
  try { await userApi.register({ username: username.value, password: password.value, email: email.value }); router.push('/login') }
  catch (e: any) { error.value = e.message || '注册失败' }
  finally { loading.value = false }
}
</script>

<template>
  <div class="auth-page">
    <form class="auth-card" @submit.prevent="onSubmit">
      <h1>注册 Ruoxi Mall</h1>
      <div v-if="error" class="error-msg">{{ error }}</div>
      <input v-model="username" placeholder="用户名" />
      <input v-model="password" type="password" placeholder="密码" />
      <input v-model="email" placeholder="邮箱（选填）" />
      <button class="btn btn-primary" :disabled="loading" style="width:100%;padding:12px">
        {{ loading ? '注册中...' : '注册' }}
      </button>
      <p class="switch-link">已有账号？<router-link to="/login">立即登录</router-link></p>
    </form>
  </div>
</template>

<style scoped>
.auth-page { display: flex; justify-content: center; padding-top: 80px; }
.auth-card { width: 100%; max-width: 380px; background: #fff; padding: 36px 28px; border-radius: var(--radius-lg); box-shadow: var(--shadow-lg); }
.auth-card h1 { text-align: center; font-size: 1.3rem; margin-bottom: 24px; }
.auth-card input { width: 100%; padding: 11px 14px; border: 1px solid var(--border-dark); border-radius: var(--radius); font-size: 0.9rem; outline: none; margin-bottom: 14px; }
.auth-card input:focus { border-color: var(--primary); }
.error-msg { background: rgba(255,71,87,0.08); color: var(--primary); padding: 10px 14px; border-radius: var(--radius-sm); margin-bottom: 14px; font-size: 0.88rem; }
.switch-link { text-align: center; margin-top: 16px; font-size: 0.88rem; color: var(--text-secondary); }
.switch-link a { color: var(--primary); font-weight: 500; }
</style>
