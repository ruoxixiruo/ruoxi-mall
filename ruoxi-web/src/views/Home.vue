<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { productApi } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import type { ProductVO } from '@/types'

const products = ref<ProductVO[]>([])
const categories = ref<any[]>([])
const activeCategory = ref<number | null>(null)
const loading = ref(true)

async function loadProducts(catId?: number | null) {
  loading.value = true
  try {
    const res: any = await productApi.list({ page: 1, size: 50, categoryId: catId })
    products.value = res.data?.records || []
  } finally { loading.value = false }
}

function filterByCategory(catId: number | null) {
  activeCategory.value = catId
  loadProducts(catId)
}

function onVisibilityChange() {
  if (!document.hidden) {
    loadProducts(activeCategory.value)
  }
}

onMounted(async () => {
  try {
    const catRes: any = await productApi.categories()
    categories.value = catRes.data || []
  } catch {}
  loadProducts(null)
  document.addEventListener('visibilitychange', onVisibilityChange)
})

onUnmounted(() => {
  document.removeEventListener('visibilitychange', onVisibilityChange)
})
</script>

<template>
  <div v-if="loading" class="loading">加载中...</div>
  <template v-else>
    <div class="category-tabs" v-if="categories.length">
      <button :class="['cat-tab', { active: activeCategory === null }]" @click="filterByCategory(null)">全部</button>
      <button v-for="c in categories" :key="c.id" :class="['cat-tab', { active: activeCategory === c.id }]" @click="filterByCategory(c.id)">{{ c.name }}</button>
    </div>
    <div v-if="products.length" class="product-grid">
      <ProductCard v-for="p in products" :key="p.id" :product="p" />
    </div>
    <div v-else class="empty"><div class="empty-icon">📦</div><p>暂无商品，请先到管理后台添加</p></div>
  </template>
</template>

<style scoped>
.category-tabs { display: flex; gap: 8px; margin-bottom: 20px; flex-wrap: wrap; }
.cat-tab { padding: 6px 16px; border-radius: 20px; background: #fff; border: 1px solid var(--border); font-size: 0.84rem; cursor: pointer; transition: all 0.2s; }
.cat-tab.active { background: var(--primary); color: #fff; border-color: var(--primary); }
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px; }
</style>
