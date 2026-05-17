<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi } from '@/api/product'
import { favoriteApi } from '@/api/favorite'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import SkuSelector from '@/components/SkuSelector.vue'
import ReviewSection from '@/components/ReviewSection.vue'
import ProductCard from '@/components/ProductCard.vue'
import type { ProductVO, SkuVO } from '@/types'

const route = useRoute(); const router = useRouter()
const cart = useCartStore(); const user = useUserStore()
const product = ref<ProductVO | null>(null)
const related = ref<ProductVO[]>([])
const activeImg = ref('')
const selectedSku = ref<number | null>(null)
const quantity = ref(1)
const adding = ref(false)
const favorited = ref(false)
const loading = ref(true)

const currentSku = computed<SkuVO | null>(() =>
  product.value?.skus?.find(s => s.id === selectedSku.value) || null
)
const currentPrice = computed(() => currentSku.value?.price ?? product.value?.price ?? 0)
const currentStock = computed(() => currentSku.value?.stock ?? product.value?.stock ?? 0)
const allImages = computed(() => {
  const urls: string[] = []
  if (product.value?.imageUrl) urls.push(product.value.imageUrl)
  product.value?.images?.forEach(img => {
    if (!urls.includes(img.imageUrl)) urls.push(img.imageUrl)
  })
  return urls
})

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const [detail, rel] = await Promise.all([
      productApi.detail(id),
      productApi.recommendRelated(id)
    ])
    product.value = (detail as any).data
    related.value = (rel as any).data || []
    // 合并封面图和图片列表
    const imgs = product.value?.images?.length
      ? product.value.images.map(i => i.imageUrl)
      : []
    if (product.value?.imageUrl && !imgs.includes(product.value.imageUrl)) {
      imgs.unshift(product.value.imageUrl)
    }
    activeImg.value = imgs[0] || ''
    // 默认选中第一个在售规格
    const firstActive = product.value?.skus?.find(s => s.status === 1)
    if (firstActive) selectedSku.value = firstActive.id
  } finally { loading.value = false }
})

const needSku = computed(() => product.value?.skus?.length && product.value.skus.filter(s => s.status === 1).length)

async function addToCart() {
  if (needSku.value && !selectedSku.value) {
    alert('请选择商品规格')
    return
  }
  adding.value = true
  try {
    await cart.addToCart(product.value!.id, selectedSku.value, quantity.value)
    const res: any = await productApi.detail(product.value!.id)
    product.value = res.data
  } catch (e: any) { alert(e.message) }
  finally { adding.value = false }
}

async function toggleFavorite() {
  if (!user.isLoggedIn) { router.push('/login'); return }
  try {
    const res: any = await favoriteApi.toggle(product.value!.id)
    const data = res.data || res
    favorited.value = data.favorited ?? !favorited.value
  } catch { /* token expired etc */ }
}

function buyNow() {
  if (!user.isLoggedIn) { router.push('/login'); return }
  addToCart().then(() => router.push('/cart'))
}
</script>

<template>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="!product" class="empty"><div class="empty-icon">📦</div><p>商品不存在</p></div>
  <div v-else class="detail">
    <!-- 主体：左侧主图 + 右侧信息 -->
    <div class="detail-main">
      <div class="detail-gallery">
        <div class="main-img">
          <button v-if="allImages.length > 1" class="arrow left" @click="activeImg = allImages[(allImages.indexOf(activeImg) - 1 + allImages.length) % allImages.length]">‹</button>
          <img :src="activeImg" :alt="product.name" />
          <button v-if="allImages.length > 1" class="arrow right" @click="activeImg = allImages[(allImages.indexOf(activeImg) + 1) % allImages.length]">›</button>
        </div>
        <div class="thumb-list" v-if="allImages.length > 1">
          <img v-for="(url, i) in allImages" :key="i" :src="url"
               :class="{ active: activeImg === url }" @click="activeImg = url" />
        </div>
      </div>

      <div class="detail-info">
        <h1>{{ product.name }}</h1>
        <div class="info-price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ currentPrice }}</span>
        </div>
        <p class="info-stock">库存 {{ currentStock }} 件</p>

        <div v-if="product.skus?.length" class="sku-section">
          <label>规格</label>
          <SkuSelector v-model="selectedSku" :skus="product.skus" :specNames="product.specNames || ''" />
        </div>

        <div class="qty-row">
          <label>数量</label>
          <div class="qty-input">
            <button @click="quantity > 1 && quantity--">−</button>
            <span>{{ quantity }}</span>
            <button @click="quantity < currentStock && quantity++">+</button>
          </div>
        </div>

        <div class="detail-actions">
          <button class="btn btn-primary btn-lg" @click="addToCart" :disabled="adding" v-if="user.isLoggedIn">
            {{ adding ? '添加中...' : '加入购物车' }}
          </button>
          <button class="btn btn-outline btn-lg" @click="buyNow" v-if="user.isLoggedIn">立即购买</button>
          <button :class="['btn', 'btn-lg', favorited ? 'btn-faved' : 'btn-outline']" @click="toggleFavorite">
            {{ favorited ? '♥ 已收藏' : '♡ 收藏' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 商品评价 -->
    <ReviewSection v-if="product" :productId="product.id" />

    <!-- 商品详情 -->
    <div class="detail-html" v-if="product.detailHtml" v-html="product.detailHtml"></div>

    <!-- 关联推荐 -->
    <div class="related-section" v-if="related.length">
      <h2 class="section-title">关联推荐</h2>
      <div class="product-grid">
        <ProductCard v-for="p in related" :key="p.id" :product="p" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.detail { max-width: 1100px; margin: 0 auto; }

/* 主体：图 + 信息 一体化卡片 */
.detail-main { display: grid; grid-template-columns: 1fr 400px; background: #fff; border-radius: var(--radius);
  overflow: hidden; box-shadow: 0 2px 16px rgba(0,0,0,0.06); }

.detail-gallery { padding: 0; background: #fafafa; }
.detail-gallery .main-img { position: relative; background: #f0f0f0; }
.detail-gallery .main-img img { width: 100%; aspect-ratio: 1; object-fit: cover; display: block; }
.arrow { position: absolute; top: 50%; transform: translateY(-50%); width: 40px; height: 40px;
  border-radius: 50%; border: none; background: rgba(255,255,255,0.85); color: #333; font-size: 1.5rem;
  cursor: pointer; display: flex; align-items: center; justify-content: center; z-index: 1;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12); }
.arrow:hover { background: #fff; }
.arrow.left { left: 8px; }
.arrow.right { right: 8px; }
.thumb-list { display: flex; gap: 8px; padding: 12px; }
.thumb-list img { width: 56px; height: 56px; border-radius: 6px; object-fit: cover;
  border: 2px solid transparent; cursor: pointer; transition: border-color 0.2s; }
.thumb-list img:hover { border-color: var(--primary); opacity: 0.85; }
.thumb-list img.active { border-color: var(--primary); }

/* 右侧信息区 */
.detail-info { padding: 32px 28px; display: flex; flex-direction: column; }
.info-category { font-size: 0.8rem; color: var(--text-secondary); margin: 0 0 6px; }
.detail-info h1 { font-size: 1.25rem; font-weight: 700; margin: 0 0 16px; line-height: 1.5; color: #1a1a1a; }
.info-price { display: flex; align-items: baseline; margin-bottom: 4px; }
.price-symbol { font-size: 1rem; color: var(--primary); font-weight: 600; margin-right: 2px; }
.price-value { font-size: 2rem; color: var(--primary); font-weight: 700; line-height: 1; }
.info-stock { font-size: 0.82rem; color: var(--text-secondary); margin: 6px 0 0; }
.detail-info label { display: block; font-size: 0.85rem; font-weight: 600; color: #333; margin: 20px 0 8px; }
.qty-input { display: inline-flex; align-items: center; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); }
.qty-input button { width: 36px; height: 36px; border: none; background: #f5f5f5; font-size: 1rem; cursor: pointer; }
.qty-input span { width: 48px; text-align: center; font-size: 0.95rem; }
.detail-actions { display: flex; gap: 12px; margin-top: auto; padding-top: 24px; }
.btn-lg { padding: 8px 20px; font-size: 0.88rem; border-radius: var(--radius-sm); }
.btn-faved { background: #fff0f0; color: var(--primary); border: 1px solid var(--primary); }

/* 详情描述 */
.detail-html { margin-top: 32px; padding: 28px 32px; background: #fff; border-radius: var(--radius);
  box-shadow: 0 2px 12px rgba(0,0,0,0.04); }

/* 关联推荐 */
.related-section { margin-top: 40px; }
.section-title { font-size: 1.15rem; font-weight: 700; margin-bottom: 16px; }
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 12px; }

@media (max-width: 768px) {
  .detail-main { grid-template-columns: 1fr; }
  .detail-info { padding: 20px; }
}
</style>
