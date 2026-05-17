<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { orderApi } from '@/api/order'
import { paymentApi } from '@/api/payment'
import type { OrderVO } from '@/types'

const route = useRoute()
const order = ref<OrderVO | null>(null)
const paying = ref(false)

onMounted(async () => {
  const id = Number(route.params.id)
  const res: any = await orderApi.detail(id)
  order.value = res.data
})

async function pay() {
  if (!order.value) return
  paying.value = true
  try { await paymentApi.pay(order.value.id); location.reload() }
  catch (e: any) { alert(e.message) }
  finally { paying.value = false }
}

const tagClass = (s: number) => ['tag-orange','tag-blue','tag-blue','tag-green','',''][s] || ''
</script>

<template>
  <div v-if="!order" class="loading">加载中...</div>
  <div v-else class="detail-page" style="max-width:680px">
    <div class="flex-between" style="margin-bottom:20px">
      <h1 class="page-title" style="margin-bottom:0">订单详情</h1>
      <span :class="['tag', tagClass(order.status)]">{{ order.statusText }}</span>
    </div>

    <div class="card" style="margin-bottom:14px">
      <h3>收货信息</h3>
      <template v-if="order.receiver">
        <p>{{ order.receiver }} {{ order.phone }}</p>
        <p class="text-sm text-secondary">{{ order.address }}</p>
      </template>
      <p v-else class="text-sm text-secondary">未填写收货信息</p>
    </div>

    <div class="card" style="margin-bottom:14px">
      <h3>商品明细</h3>
      <div v-for="i in order.items" :key="i.productId" class="item-row">
        <span>{{ i.productName }}</span>
        <span class="text-sm">¥{{ i.price }} × {{ i.quantity }}</span>
      </div>
      <div class="total-row">
        <div v-if="order.discountAmount > 0" class="text-sm text-secondary" style="text-decoration:line-through">原价 ¥{{ order.totalPrice }}</div>
        <div>优惠 -¥{{ order.discountAmount || 0 }}</div>
        <div>实付 <span class="price" style="font-size:1.3rem">¥{{ order.payAmount || order.totalPrice }}</span></div>
      </div>
    </div>

    <div class="card">
      <div class="info-row"><span>订单编号</span><span class="text-sm text-secondary">{{ order.orderNo }}</span></div>
      <div class="info-row"><span>下单时间</span><span class="text-sm text-secondary">{{ order.createdAt?.replace('T',' ') }}</span></div>
    </div>

    <div v-if="order.status === 0" style="text-align:center;margin-top:20px">
      <button class="btn btn-primary btn-lg" :disabled="paying" @click="pay">
        {{ paying ? '支付中...' : '立即支付 ¥' + (order.payAmount || order.totalPrice) }}
      </button>
    </div>
  </div>
</template>

<style scoped>
h3 { font-size: 0.95rem; margin-bottom: 8px; }
.item-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid var(--border); }
.total-row { text-align: right; padding-top: 12px; font-weight: 600; }
.info-row { display: flex; justify-content: space-between; padding: 6px 0; }
.btn-lg { padding: 8px 24px; font-size: 0.88rem; }
</style>
