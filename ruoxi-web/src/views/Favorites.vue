<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { favoriteApi } from '@/api/favorite'

const router = useRouter()
const items = ref<any[]>([])
const loading = ref(true)

onMounted(load)
async function load() {
  loading.value = true
  try {
    const res: any = await favoriteApi.list()
    items.value = res.data || res || []
  } finally { loading.value = false }
}

async function remove(productId: number) {
  await favoriteApi.remove(productId)
  items.value = items.value.filter(i => i.id !== productId)
}
</script>

<template>
  <h1 class="page-title">我的收藏</h1>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="!items.length" class="empty"><p>暂无收藏</p></div>
  <div v-else class="fav-grid">
    <div
      v-for="item in items"
      :key="item.id"
      :class="['fav-card', { disabled: item.status === 0 }]"
      @click="item.status !== 0 && router.push(`/product/${item.id}`)"
    >
      <img :src="item.imageUrl" class="fav-img" />
      <div class="fav-info">
        <p class="fav-name">{{ item.name }}</p>
        <p class="fav-price">¥{{ item.price }}</p>
        <p v-if="item.status === 0" class="fav-off">已下架</p>
      </div>
      <button class="fav-del" @click.stop="remove(item.id)">×</button>
    </div>
  </div>
</template>

<style scoped>
.fav-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 12px; }
.fav-card { position: relative; background: #fff; border-radius: var(--radius); overflow: hidden;
  cursor: pointer; transition: box-shadow 0.2s; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.fav-card:hover:not(.disabled) { box-shadow: 0 4px 16px rgba(0,0,0,0.12); }
.fav-card.disabled { opacity: 0.5; cursor: default; }
.fav-img { width: 100%; aspect-ratio: 1; object-fit: cover; background: #f0f0f0; }
.fav-info { padding: 12px; }
.fav-name { font-size: 0.9rem; margin: 0 0 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.fav-price { color: var(--primary); font-weight: 600; margin: 0; }
.fav-off { color: var(--text-muted); font-size: 0.75rem; margin: 4px 0 0; }
.fav-del { position: absolute; top: 8px; right: 8px; width: 28px; height: 28px;
  border-radius: 50%; border: none; background: rgba(0,0,0,0.5); color: #fff;
  font-size: 1rem; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.fav-del:hover { background: #e74c3c; }
</style>
