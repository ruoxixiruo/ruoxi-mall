<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
const navs = [
  { path: '/admin/categories', label: '分类管理', icon: '📁' },
  { path: '/admin/products',   label: '商品管理', icon: '📦' },
  { path: '/admin/users',      label: '用户管理', icon: '👤' },
  { path: '/admin/coupons',    label: '优惠券管理', icon: '🎟️' },
]
</script>

<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <router-link to="/admin" class="sidebar-title">⚙️ 管理后台</router-link>
      <nav>
        <router-link v-for="n in navs" :key="n.path" :to="n.path"
          :class="['nav-item', { active: route.path.startsWith(n.path) }]">
          {{ n.icon }} {{ n.label }}
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <router-link to="/">← 返回商城</router-link>
      </div>
    </aside>
    <main class="admin-main">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.admin-layout { display: flex; min-height: calc(100vh - var(--header-height)); }
.sidebar {
  width: 200px; background: #fff; border-right: 1px solid var(--border);
  padding: 20px 0; display: flex; flex-direction: column;
}
.sidebar-title { display: block; padding: 0 20px 16px; font-size: 1rem; font-weight: 700; border-bottom: 1px solid var(--border); margin-bottom: 12px; }
.nav-item { display: block; padding: 10px 20px; font-size: 0.9rem; color: var(--text-secondary); transition: all 0.2s; }
.nav-item:hover, .nav-item.active { color: var(--primary); background: rgba(255,71,87,0.04); }
.sidebar-footer { margin-top: auto; padding: 16px 20px; border-top: 1px solid var(--border); font-size: 0.82rem; }
.sidebar-footer a { color: var(--text-muted); }
.admin-main { flex: 1; padding: 24px; overflow-y: auto; }
@media (max-width: 768px) { .sidebar { display: none; } .admin-main { padding: 12px; } }
</style>
