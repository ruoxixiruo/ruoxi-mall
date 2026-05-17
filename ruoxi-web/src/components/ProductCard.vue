<script setup lang="ts">
import type { ProductVO } from '@/types'
defineProps<{ product: ProductVO }>()
</script>

<template>
  <router-link :to="`/product/${product.id}`" class="product-card">
    <div class="card-img">
      <img :src="product.imageUrl" :alt="product.name" />
    </div>
    <div class="card-body">
      <h3 class="card-name">{{ product.name }}</h3>
      <p class="card-desc text-secondary text-sm">{{ product.description }}</p>
      <div class="flex-between">
        <span class="price">{{ product.price }}</span>
        <span class="text-muted text-sm">库存 {{ product.stock }}</span>
      </div>
    </div>
  </router-link>
</template>

<style scoped>
.product-card {
  display: block; background: var(--bg-card); border-radius: var(--radius);
  overflow: hidden; box-shadow: var(--shadow-sm);
  transition: transform 0.2s, box-shadow 0.2s;
}
.product-card:hover { transform: translateY(-2px); box-shadow: var(--shadow); }
.card-img {
  width: 100%; aspect-ratio: 1; overflow: hidden; background: #f0f0f0;
}
.card-img img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.product-card:hover .card-img img { transform: scale(1.05); }
.card-body { padding: 12px; }
.card-name { font-size: 0.9rem; font-weight: 500; margin-bottom: 4px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-desc { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 8px; }
</style>
