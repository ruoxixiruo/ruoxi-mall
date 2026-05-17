<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { couponApi } from '@/api/coupon'
import type { CouponVO } from '@/types'

const myCoupons = ref<CouponVO[]>([])
const centerCoupons = ref<any[]>([])
const claiming = ref<Record<number, boolean>>({})

onMounted(async () => {
  const [myRes, centerRes] = await Promise.all([
    couponApi.myCoupons(),
    couponApi.center()
  ])
  myCoupons.value = (myRes as any).data || []
  centerCoupons.value = (centerRes as any).data || []
})

const claimedCouponIds = computed(() => new Set(myCoupons.value.map(c => c.couponId)))

function canClaim(c: any) {
  return !claimedCouponIds.value.has(c.id) && !claiming.value[c.id]
}

async function doClaim(coupon: any) {
  claiming.value[coupon.id] = true
  try {
    await couponApi.receive(coupon.id)
    const res: any = await couponApi.myCoupons()
    myCoupons.value = res.data || []
  } catch (e: any) {
    alert(e.message)
  } finally {
    claiming.value[coupon.id] = false
  }
}

function desc(c: any) {
  if (c.type === 1) return `满 ¥${c.minAmount} 减 ¥${c.value}`
  return `满 ¥${c.minAmount} 打 ${(c.value * 10).toFixed(1)} 折`
}

const statusText = (s: number) => ['未使用', '已使用', '已过期'][s] || ''
</script>

<template>
  <!-- 领取中心 -->
  <h1 class="page-title">领取中心</h1>
  <div v-if="!centerCoupons.length" class="empty" style="margin-bottom:28px">
    <div class="empty-icon">🎟️</div><p>暂无可领取的优惠券</p>
  </div>
  <div v-else class="coupon-list" style="margin-bottom:28px">
    <div v-for="c in centerCoupons" :key="c.id" class="coupon-card card" :class="{ used: claimedCouponIds.has(c.id) }">
      <div class="coupon-left">
        <div class="coupon-value">{{ c.type === 1 ? '¥' + c.value : (c.value * 10).toFixed(1) + '折' }}</div>
        <div class="coupon-name">{{ c.name }}</div>
      </div>
      <div class="coupon-right">
        <p>{{ desc(c) }}</p>
        <p class="text-sm text-secondary">{{ c.endTime?.slice(0, 10) }} 到期</p>
        <button v-if="claimedCouponIds.has(c.id)" class="btn btn-sm" disabled style="margin-top:6px">已领取</button>
        <button v-else class="btn btn-sm btn-primary" style="margin-top:6px" :disabled="claiming[c.id]" @click="doClaim(c)">
          {{ claiming[c.id] ? '领取中...' : '立即领取' }}
        </button>
      </div>
    </div>
  </div>

  <!-- 我的优惠券 -->
  <h1 class="page-title">我的优惠券</h1>
  <div v-if="!myCoupons.length" class="empty">
    <div class="empty-icon">🎟️</div><p>暂无优惠券</p>
  </div>
  <div v-else class="coupon-list">
    <div v-for="c in myCoupons" :key="c.id" class="coupon-card card" :class="{ used: c.status !== 0 }">
      <div class="coupon-left">
        <div class="coupon-value">{{ c.type === 1 ? '¥' + c.value : (c.value * 10).toFixed(1) + '折' }}</div>
        <div class="coupon-name">{{ c.name }}</div>
      </div>
      <div class="coupon-right">
        <p>{{ desc(c) }}</p>
        <p class="text-sm text-secondary">{{ c.endTime?.slice(0, 10) }} 到期</p>
        <span class="tag" :class="c.status === 0 ? 'tag-red' : ''">{{ statusText(c.status) }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.coupon-list { display: flex; flex-direction: column; gap: 12px; max-width: 640px; }
.coupon-card { display: flex; border-left: 4px solid var(--primary); }
.coupon-card.used { opacity: 0.55; border-left-color: var(--border-dark); }
.coupon-left { padding-right: 20px; border-right: 1px dashed var(--border); text-align: center; }
.coupon-value { font-size: 1.8rem; font-weight: 700; color: var(--primary); }
.coupon-name { font-size: 0.88rem; margin-top: 4px; }
.coupon-right { flex: 1; padding-left: 20px; }
</style>
