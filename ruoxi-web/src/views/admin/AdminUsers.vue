<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const users = ref<any[]>([])
const showForm = ref(false)
const form = ref({ username: '', password: '', email: '', phone: '', role: 0 })

onMounted(() => load())
async function load() { const res: any = await adminApi.listUsers({ page: 1, size: 50 }); users.value = res.data?.records || [] }
async function createUser() {
  if (!form.value.username || !form.value.password) return alert('请填写用户名和密码')
  await adminApi.createUser(form.value); showForm.value = false; load()
}
async function toggleStatus(user: any) {
  const newStatus = user.status === 1 ? 0 : 1
  await adminApi.toggleUserStatus(user.id, newStatus); load()
}
const toastMsg = ref('')

async function resetPwd(user: any) {
  await adminApi.resetPassword(user.id)
  toastMsg.value = `已重置「${user.username}」的密码为默认密码`
  setTimeout(() => { toastMsg.value = '' }, 2500)
}
</script>

<template>
  <div class="flex-between" style="margin-bottom:16px">
    <h1 class="page-title" style="margin:0">用户管理</h1>
    <button class="btn btn-primary btn-sm" @click="showForm = true">新增用户</button>
  </div>
  <table class="table" v-if="users.length">
    <thead><tr><th>ID</th><th>用户名</th><th>邮箱</th><th>角色</th><th>状态</th><th>操作</th></tr></thead>
    <tbody>
      <tr v-for="u in users" :key="u.id">
        <td>{{ u.id }}</td><td>{{ u.username }}</td><td>{{ u.email || '-' }}</td>
        <td><span :class="['tag', u.role === 1 ? 'tag-red' : '']">{{ u.role === 1 ? '管理员' : '用户' }}</span></td>
        <td><span :class="['tag', u.status === 1 ? 'tag-green' : '']">{{ u.status === 1 ? '正常' : '禁用' }}</span></td>
        <td>
          <button class="btn btn-sm btn-outline" @click="toggleStatus(u)">{{ u.status === 1 ? '禁用' : '启用' }}</button>
          <button class="btn btn-sm btn-outline" @click="resetPwd(u)">重置密码</button>
        </td>
      </tr>
    </tbody>
  </table>
  <div v-if="toastMsg" class="toast">{{ toastMsg }}</div>
  <div v-else-if="!users.length" class="empty"><p>暂无用户</p></div>

  <div v-if="showForm" class="modal-mask" @click.self="showForm=false">
    <div class="modal card">
      <h3>新增用户</h3>
      <label>用户名</label><input v-model="form.username" />
      <label>密码</label><input v-model="form.password" type="password" />
      <label>邮箱</label><input v-model="form.email" />
      <label>手机</label><input v-model="form.phone" />
      <label>角色</label><select v-model.number="form.role" style="width:100%;padding:8px;border:1px solid var(--border-dark);border-radius:var(--radius-sm)"><option :value="0">普通用户</option><option :value="1">管理员</option></select>
      <div class="modal-actions"><button class="btn btn-outline" @click="showForm=false">取消</button><button class="btn btn-primary" @click="createUser">创建</button></div>
    </div>
  </div>
</template>

<style scoped>
.table { width: 100%; border-collapse: collapse; background: #fff; border-radius: var(--radius); overflow: hidden; }
.table th, .table td { padding: 10px 14px; text-align: left; border-bottom: 1px solid var(--border); font-size: 0.88rem; }
.table th { background: #fafafa; font-weight: 600; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 200; display: flex; align-items: center; justify-content: center; }
.modal { width: 420px; max-width: 90vw; }
.modal h3 { margin-bottom: 16px; }
.modal label { display: block; font-size: 0.82rem; color: var(--text-secondary); margin: 8px 0 4px; }
.modal input, .modal select { width: 100%; padding: 8px 12px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); font-size: 0.88rem; outline: none; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.toast { position: fixed; top: 20px; left: 50%; transform: translateX(-50%); background: #2ed573;
  color: #fff; padding: 10px 24px; border-radius: 8px; font-size: 0.9rem; z-index: 999;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15); animation: fadeIn 0.3s; }
@keyframes fadeIn { from { opacity: 0; top: 10px; } to { opacity: 1; top: 20px; } }
</style>
