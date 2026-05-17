<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi } from '@/api/order'
import { reviewApi } from '@/api/review'
import type { OrderVO } from '@/types'

const router = useRouter()
const orders = ref<OrderVO[]>([])
const statusFilter = ref<number | null>(null)
const loading = ref(false)

const statuses = [
  { value: null, label: '全部' },
  { value: 0, label: '待支付' },
  { value: 1, label: '已支付' },
  { value: 2, label: '已发货' },
  { value: 3, label: '已完成' },
  { value: 4, label: '已取消' },
]

const reviewOrder = ref<OrderVO | null>(null)
const reviewContent = ref('')
const reviewRating = ref(5)
const isAppend = ref(false)

onMounted(() => load())

async function load() {
  loading.value = true
  try {
    const res: any = await orderApi.list({ status: statusFilter.value, size: 50 })
    orders.value = res.data?.records || []
  } finally { loading.value = false }
}

async function doPay(id: number) { await orderApi.pay(id); load() }
async function doShip(id: number) { await orderApi.ship(id); load() }
async function doComplete(id: number) { await orderApi.complete(id); load() }
async function doCancel(id: number) { await orderApi.cancel(id); load() }
async function doRemove(id: number) { if (confirm('确定删除？')) { await orderApi.remove(id); load() } }

async function openReview(o: OrderVO) {
  reviewOrder.value = o
  reviewContent.value = ''
  reviewRating.value = 5
  isAppend.value = false
  // 检查是否已评价过
  if (o.items?.length === 1) {
    const res: any = await reviewApi.list(o.items[0].productId)
    const reviews = res.data || res || []
    if (reviews.some((r: any) => r.userId === o.userId)) {
      isAppend.value = true
    }
  }
}

async function submitReview() {
  if (!reviewOrder.value || !reviewContent.value.trim()) return
  for (const item of reviewOrder.value.items || []) {
    if (isAppend.value) {
      await reviewApi.append(item.productId, reviewContent.value)
    } else {
      await reviewApi.create({ productId: item.productId, content: reviewContent.value, rating: reviewRating.value })
    }
  }
  reviewOrder.value = null
  load()
}

const tagClass = (s: number) => ['tag-orange','tag-blue','tag-blue','tag-green','',''][s] || ''

function stars(n: number) { return '★'.repeat(n) + '☆'.repeat(5 - n) }
</script>

<template>
  <h1 class="page-title">我的订单</h1>
  <div class="status-tabs">
    <button v-for="s in statuses" :key="s.value"
            :class="['tab', { active: statusFilter === s.value }]"
            @click="statusFilter = s.value; load()">{{ s.label }}</button>
  </div>
  <div v-if="loading" class="loading">加载中...</div>
  <div v-else-if="!orders.length" class="empty"><div class="empty-icon">📋</div><p>暂无订单</p></div>
  <div v-else class="order-list">
    <div v-for="o in orders" :key="o.id" class="order-card card" @click="router.push(`/order/${o.id}`)">
      <div class="flex-between" style="margin-bottom:10px">
        <span class="text-sm text-secondary">{{ o.orderNo }}</span>
        <span :class="['tag', tagClass(o.status)]">{{ o.statusText }}</span>
      </div>
      <div v-for="i in o.items" :key="i.productId" class="order-item">
        <span>{{ i.productName }}</span>
        <span class="text-sm">×{{ i.quantity }} <span class="price">{{ i.price }}</span></span>
      </div>
      <div class="flex-between" style="margin-top:12px;padding-top:10px;border-top:1px solid var(--border)">
        <span class="text-sm text-secondary">{{ o.createdAt?.slice(0,10) }}</span>
        <div style="text-align:right">
          <span v-if="o.discountAmount > 0" class="text-sm text-secondary" style="text-decoration:line-through;margin-right:6px">¥{{ o.totalPrice }}</span>
          <span class="price" style="font-size:1.1rem">¥{{ o.payAmount || o.totalPrice }}</span>
        </div>
      </div>
      <div style="text-align:right;margin-top:8px;display:flex;gap:8px;justify-content:flex-end">
        <button v-if="o.status === 0" class="btn btn-sm btn-primary" @click.stop="doPay(o.id)">支付</button>
        <button v-if="o.status === 1" class="btn btn-sm btn-primary" @click.stop="doShip(o.id)">发货</button>
        <button v-if="o.status === 2" class="btn btn-sm btn-primary" @click.stop="doComplete(o.id)">确认完成</button>
        <button v-if="o.status === 3" class="btn btn-sm btn-outline" @click.stop="openReview(o)">评价</button>
        <button v-if="o.status === 4" class="btn btn-sm btn-outline" @click.stop="doRemove(o.id)">删除</button>
        <button v-if="o.status === 0" class="btn btn-sm btn-outline" @click.stop="doCancel(o.id)">取消</button>
      </div>
    </div>
  </div>

  <!-- 评价弹窗 -->
  <div v-if="reviewOrder" class="modal-mask" @click.self="reviewOrder = null">
    <div class="modal card">
      <h3>{{ isAppend ? '追加评价' : '评价订单' }}</h3>
      <div v-if="!isAppend" class="rating-row">
        <span class="stars" style="font-size:1.2rem">{{ stars(reviewRating) }}</span>
        <input type="range" v-model.number="reviewRating" min="1" max="5" style="flex:1;margin-left:12px" />
      </div>
      <textarea v-model="reviewContent" :placeholder="isAppend ? '补充您的使用体验...' : '分享您的使用体验...'" rows="4" style="width:100%;margin-top:12px;padding:10px;border:1px solid var(--border-dark);border-radius:var(--radius-sm);font-size:0.88rem;outline:none;resize:vertical;box-sizing:border-box" />
      <div class="modal-actions">
        <button class="btn btn-outline" @click="reviewOrder = null">取消</button>
        <button class="btn btn-primary" @click="submitReview">{{ isAppend ? '追加' : '提交评价' }}</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.status-tabs { display: flex; gap: 8px; margin-bottom: 20px; flex-wrap: wrap; }
.tab { padding: 6px 16px; border-radius: var(--radius); background: #fff; border: 1px solid var(--border);
  font-size: 0.82rem; cursor: pointer; transition: all 0.2s; }
.tab.active { background: var(--primary); color: #fff; border-color: var(--primary); }
.order-list { display: flex; flex-direction: column; gap: 12px; }
.order-card { cursor: pointer; transition: box-shadow 0.2s; }
.order-card:hover { box-shadow: var(--shadow); }
.order-item { display: flex; justify-content: space-between; padding: 6px 0; font-size: 0.9rem; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 200; display: flex; align-items: center; justify-content: center; }
.modal { width: 440px; max-width: 90vw; }
.modal h3 { margin-bottom: 12px; }
.modal textarea:focus { border-color: var(--primary); }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.rating-row { display: flex; align-items: center; }
.stars { color: #f39c12; letter-spacing: 2px; }
</style>
