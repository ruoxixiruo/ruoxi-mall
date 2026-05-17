<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { productApi } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import type { ProductVO } from '@/types'

const route = useRoute()
const products = ref<ProductVO[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const keyword = ref('')

onMounted(() => {
  keyword.value = (route.query.keyword as string) || ''; load()
  document.addEventListener('visibilitychange', onVisibilityChange)
})
watch(() => route.query.keyword, v => { keyword.value = (v as string) || ''; page.value = 1; load() })

function onVisibilityChange() {
  if (!document.hidden) load()
}

onUnmounted(() => {
  document.removeEventListener('visibilitychange', onVisibilityChange)
})

async function load() {
  loading.value = true
  try {
    const res: any = await productApi.list({ page: page.value, size: 20, keyword: keyword.value })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function changePage(p: number) { page.value = p; load() }
</script>

<template>
  <div>
    <h1 class="page-title" v-if="keyword">搜索 "{{ keyword }}" ({{ total }} 件)</h1>
    <h1 class="page-title" v-else>全部商品</h1>
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="!products.length" class="empty">
      <div class="empty-icon">📦</div><p>暂无商品</p>
    </div>
    <template v-else>
      <div class="product-grid">
        <ProductCard v-for="p in products" :key="p.id" :product="p" />
      </div>
      <div class="pagination" v-if="total > 20">
        <button :disabled="page <= 1" @click="changePage(page - 1)">上一页</button>
        <span>{{ page }} / {{ Math.ceil(total / 20) }}</span>
        <button :disabled="page >= Math.ceil(total / 20)" @click="changePage(page + 1)">下一页</button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.product-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px;
}
.pagination { display: flex; justify-content: center; align-items: center; gap: 16px; margin-top: 24px; padding: 16px; }
.pagination button { padding: 8px 20px; border: 1px solid var(--border-dark); border-radius: var(--radius); background: #fff; }
.pagination button:disabled { opacity: 0.4; }
</style>
