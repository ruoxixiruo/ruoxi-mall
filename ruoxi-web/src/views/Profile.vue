<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const user = useUserStore()
onMounted(() => user.fetchProfile())
</script>

<template>
  <h1 class="page-title">个人中心</h1>
  <div v-if="!user.profile" class="loading">加载中...</div>
  <div v-else class="profile card" style="max-width:480px">
    <div class="avatar">{{ user.profile.username?.charAt(0)?.toUpperCase() }}</div>
    <div class="info-item"><label>用户名</label><span>{{ user.profile.username }}</span></div>
    <div class="info-item"><label>邮箱</label><span>{{ user.profile.email || '未设置' }}</span></div>
    <div class="info-item"><label>手机</label><span>{{ user.profile.phone || '未设置' }}</span></div>
    <div class="info-item"><label>注册时间</label><span>{{ user.profile.createdAt?.slice(0,10) }}</span></div>
    <div style="margin-top:20px;display:flex;gap:10px">
      <router-link to="/address" class="btn btn-outline" style="flex:1;text-align:center">管理收货地址</router-link>
      <router-link to="/orders" class="btn btn-outline" style="flex:1;text-align:center">我的订单</router-link>
    </div>
  </div>
</template>

<style scoped>
.avatar { width: 72px; height: 72px; border-radius: 50%; background: var(--primary);
  color: #fff; font-size: 2rem; font-weight: 700; display: flex;
  align-items: center; justify-content: center; margin: 0 auto 24px; }
.info-item { display: flex; padding: 14px 0; border-bottom: 1px solid var(--border); }
.info-item label { width: 80px; color: var(--text-secondary); font-size: 0.9rem; }
</style>
