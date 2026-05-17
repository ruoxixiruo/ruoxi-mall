<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { addressApi } from '@/api/address'
import { couponApi } from '@/api/coupon'
import { orderApi } from '@/api/order'
import type { AddressVO, CouponVO } from '@/types'

const router = useRouter()
const cart = useCartStore()
const addresses = ref<AddressVO[]>([])
const selectedAddr = ref<number | null>(null)
const coupons = ref<CouponVO[]>([])
const selectedCoupon = ref<number | null>(null)
const submitting = ref(false)

onMounted(async () => {
  const [addrRes, coupRes] = await Promise.all([addressApi.list(), couponApi.available(cart.selectedTotal)])
  addresses.value = (addrRes as any).data || []
  coupons.value = (coupRes as any).data || []
  selectedAddr.value = addresses.value.find((a: AddressVO) => a.isDefault)?.id || addresses.value[0]?.id || null
})

const discountAmount = () => {
  const c = coupons.value.find(c => c.id === selectedCoupon.value)
  if (!c) return 0
  if (c.type === 1) return c.value
  return cart.selectedTotal * (1 - c.value)
}
const finalPrice = () => Math.max(0, cart.selectedTotal - discountAmount())

async function submit() {
  if (!selectedAddr.value) { alert('请选择地址'); return }
  submitting.value = true
  try { await orderApi.create(selectedCoupon.value, selectedAddr.value); router.push('/orders') }
  catch (e: any) { alert(e.message) }
  finally { submitting.value = false }
}
</script>

<template>
  <h1 class="page-title">确认订单</h1>
  <div class="checkout-grid">
    <div>
      <div class="card" style="margin-bottom:16px">
        <h3>收货地址</h3>
        <div v-if="!addresses.length" class="text-sm text-secondary">暂无地址，<router-link to="/address" style="color:var(--primary)">去新增</router-link></div>
        <div v-for="a in addresses" :key="a.id" :class="['addr-option', { active: selectedAddr === a.id }]" @click="selectedAddr = a.id">
          <b>{{ a.receiver }}</b> {{ a.phone }}<br>
          <span class="text-sm text-secondary">{{ a.province }}{{ a.city }}{{ a.district }} {{ a.detail }}</span>
        </div>
      </div>
      <div class="card">
        <h3>商品信息</h3>
        <div v-for="i in cart.items.filter(i => i.selected)" :key="i.id" class="checkout-item">
          <img :src="i.productImage" width="60" height="60" style="border-radius:4px;object-fit:cover" />
          <div class="flex-1">
            <p>{{ i.productName }}</p>
            <p v-if="i.skuName" class="text-sm text-secondary">{{ i.skuName }}</p>
          </div>
          <span class="text-sm">×{{ i.quantity }}</span>
          <span class="price">¥{{ (i.price * i.quantity).toFixed(2) }}</span>
        </div>
      </div>
    </div>
    <div class="card summary-card">
      <h3>优惠券</h3>
      <select v-model="selectedCoupon" style="width:100%;padding:8px;border-radius:var(--radius-sm);border:1px solid var(--border-dark);margin-bottom:16px">
        <option :value="null">不使用优惠券</option>
        <option v-for="c in coupons" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
      <div class="summary-row"><span>商品金额</span><span>¥{{ cart.selectedTotal.toFixed(2) }}</span></div>
      <div class="summary-row"><span>优惠</span><span class="price">-¥{{ discountAmount().toFixed(2) }}</span></div>
      <div class="summary-row" style="font-weight:700;font-size:1.1rem;border-top:1px solid var(--border);padding-top:12px">
        <span>应付</span><span class="price" style="font-size:1.3rem">¥{{ finalPrice().toFixed(2) }}</span>
      </div>
      <button class="btn btn-primary" style="width:100%;padding:12px;margin-top:16px" :disabled="submitting" @click="submit">
        {{ submitting ? '提交中...' : '提交订单' }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.checkout-grid { display: grid; grid-template-columns: 1fr 340px; gap: 24px; align-items: start; }
h3 { font-size: 0.95rem; margin-bottom: 12px; }
.addr-option { padding: 10px; border: 2px solid var(--border); border-radius: var(--radius-sm); cursor: pointer; margin-bottom: 8px; }
.addr-option.active { border-color: var(--primary); background: rgba(255,71,87,0.03); }
.checkout-item { display: flex; gap: 10px; align-items: center; padding: 8px 0; border-bottom: 1px solid var(--border); }
.flex-1 { flex: 1; }
.summary-card { position: sticky; top: calc(var(--header-height) + 24px); }
.summary-row { display: flex; justify-content: space-between; padding: 6px 0; font-size: 0.9rem; }
@media (max-width: 768px) { .checkout-grid { grid-template-columns: 1fr; } }
</style>
