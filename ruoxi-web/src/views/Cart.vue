<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cart = useCartStore()

onMounted(() => cart.fetchCart())
</script>

<template>
  <h1 class="page-title">购物车</h1>
  <div v-if="!cart.items.length" class="empty">
    <div class="empty-icon">🛒</div><p>购物车是空的</p>
    <router-link to="/" class="btn btn-primary" style="margin-top:16px">去逛逛</router-link>
  </div>
  <div v-else class="cart-page">
    <div class="cart-list">
      <div v-for="item in cart.items" :key="item.id" class="cart-item card">
        <input type="checkbox" :checked="!!item.selected" @change="cart.toggleSelect(item.id)" />
        <img :src="item.productImage" class="cart-img" />
        <div class="cart-info">
          <h4>{{ item.productName }}</h4>
          <p v-if="item.skuName" class="text-sm text-secondary">{{ item.skuName }}</p>
        </div>
        <span class="price">{{ item.price }}</span>
        <div class="qty-input">
          <button @click="cart.updateQuantity(item.id, item.quantity - 1)" :disabled="item.quantity <= 1">-</button>
          <span>{{ item.quantity }}</span>
          <button @click="cart.updateQuantity(item.id, item.quantity + 1)">+</button>
        </div>
        <span class="price">{{ (item.price * item.quantity).toFixed(2) }}</span>
        <button class="btn btn-sm btn-outline" @click="cart.removeItem(item.id)">删除</button>
      </div>
    </div>
    <div class="cart-total card">
      <div class="flex-between" style="margin-bottom:12px">
        <span>已选 <b>{{ cart.count }}</b> 件</span>
        <span class="price" style="font-size:1.4rem">{{ cart.selectedTotal.toFixed(2) }}</span>
      </div>
      <button class="btn btn-primary" style="width:100%;padding:12px"
              :disabled="!cart.count" @click="router.push('/checkout')">去结算</button>
    </div>
  </div>
</template>

<style scoped>
.cart-page { display: grid; grid-template-columns: 1fr 320px; gap: 24px; align-items: start; }
.cart-list { display: flex; flex-direction: column; gap: 12px; }
.cart-item { display: flex; align-items: center; gap: 16px; }
.cart-img { width: 80px; height: 80px; border-radius: var(--radius-sm); object-fit: cover; }
.cart-info { flex: 1; min-width: 0; }
.cart-info h4 { font-size: 0.92rem; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.qty-input { display: flex; align-items: center; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); }
.qty-input button { width: 30px; height: 30px; background: #f5f5f5; font-size: 0.9rem; }
.qty-input span { width: 40px; text-align: center; }
.cart-total { position: sticky; top: calc(var(--header-height) + 24px); }
@media (max-width: 768px) { .cart-page { grid-template-columns: 1fr; } }
</style>
