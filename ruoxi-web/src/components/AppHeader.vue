<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const user = useUserStore()
const cart = useCartStore()
const keyword = ref('')

function onSearch() {
  if (keyword.value.trim()) {
    router.push(`/products?keyword=${encodeURIComponent(keyword.value.trim())}`)
  }
}
</script>

<template>
  <header class="header">
    <div class="header-inner container flex-between">
      <router-link to="/" class="logo">Ruoxi Mall</router-link>

      <div class="search-bar">
        <input v-model="keyword" @keyup.enter="onSearch" placeholder="搜索商品..." />
        <button @click="onSearch">🔍</button>
      </div>

      <nav class="nav-actions">
        <template v-if="user.isLoggedIn">
          <router-link to="/cart" class="cart-link">
            🛒 <span v-if="cart.count" class="cart-badge">{{ cart.count }}</span>
          </router-link>
          <router-link to="/favorites">收藏</router-link>
          <router-link to="/orders">订单</router-link>
          <router-link to="/coupons">优惠券</router-link>
          <router-link v-if="user.isAdmin" to="/admin">后台</router-link>
          <router-link to="/profile">{{ user.profile?.username || '我的' }}</router-link>
          <a @click="user.logout(); router.push('/')">退出</a>
        </template>
        <template v-else>
          <router-link to="/login">登录</router-link>
        </template>
      </nav>
    </div>
  </header>
</template>

<style scoped>
.header {
  position: sticky; top: 0; z-index: 100;
  background: #fff; border-bottom: 1px solid var(--border);
  box-shadow: var(--shadow-sm); height: var(--header-height);
}
.header-inner { display: flex; align-items: center; gap: 20px; height: 100%; }
.logo {
  font-size: 1.2rem; font-weight: 800; color: var(--primary);
  white-space: nowrap;
}
.search-bar {
  flex: 1; display: flex; max-width: 460px;
}
.search-bar input {
  flex: 1; padding: 8px 14px; border: 2px solid var(--primary);
  border-radius: var(--radius) 0 0 var(--radius); outline: none; font-size: 0.88rem;
}
.search-bar button {
  padding: 8px 16px; background: var(--primary); color: #fff;
  border-radius: 0 var(--radius) var(--radius) 0; font-size: 1rem;
}
.nav-actions {
  display: flex; align-items: center; gap: 16px; white-space: nowrap;
  font-size: 0.88rem;
}
.nav-actions a { cursor: pointer; transition: color 0.2s; }
.nav-actions a:hover { color: var(--primary); }
.cart-link { position: relative; font-size: 1.2rem; }
.cart-badge {
  position: absolute; top: -8px; right: -10px;
  background: var(--primary); color: #fff; font-size: 0.65rem;
  min-width: 18px; height: 18px; border-radius: 9px;
  display: flex; align-items: center; justify-content: center;
}
</style>
