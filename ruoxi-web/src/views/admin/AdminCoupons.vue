<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const coupons = ref<any[]>([])
const showForm = ref(false)
const editId = ref<number | null>(null)
const now = new Date()
const later = new Date(now.getTime() + 30 * 86400000)
const emptyForm = () => ({
  name: '', type: 1, value: 0, minAmount: 0,
  startTime: now.toISOString().slice(0,16),
  endTime: later.toISOString().slice(0,16),
  totalQty: 100
})
const form = ref(emptyForm())

onMounted(() => load())
async function load() { const res: any = await adminApi.listCoupons(); coupons.value = res.data || [] }

function openCreate() { editId.value = null; form.value = emptyForm(); showForm.value = true }
function openEdit(c: any) {
  editId.value = c.id
  form.value = {
    name: c.name, type: c.type, value: c.value, minAmount: c.minAmount,
    startTime: c.startTime?.slice(0,16) || '',
    endTime: c.endTime?.slice(0,16) || '',
    totalQty: c.totalQty
  }
  showForm.value = true
}
async function save() {
  if (!form.value.name) return alert('请填写名称')
  const data = { ...form.value, startTime: form.value.startTime + ':00', endTime: form.value.endTime + ':00' }
  if (editId.value) await adminApi.updateCoupon(editId.value, data)
  else await adminApi.createCoupon(data)
  showForm.value = false; load()
}
async function remove(id: number) { if (confirm('确定删除？')) { await adminApi.deleteCoupon(id); load() } }

function remaining(c: any) {
  return c.totalQty > 0 ? Math.max(0, c.totalQty - (c.usedQty || 0)) : '不限'
}
</script>

<template>
  <div class="flex-between" style="margin-bottom:16px">
    <h1 class="page-title" style="margin:0">优惠券管理</h1>
    <button class="btn btn-primary btn-sm" @click="openCreate">新增优惠券</button>
  </div>
  <table class="table" v-if="coupons.length">
    <thead><tr><th>ID</th><th>名称</th><th>类型</th><th>面值</th><th>门槛</th><th>已领取</th><th>剩余</th><th>有效期</th><th>操作</th></tr></thead>
    <tbody>
      <tr v-for="c in coupons" :key="c.id">
        <td>{{ c.id }}</td><td>{{ c.name }}</td>
        <td><span class="tag">{{ c.type === 1 ? '满减' : '折扣' }}</span></td>
        <td>{{ c.type === 1 ? '¥' + c.value : (c.value * 10).toFixed(1) + '折' }}</td>
        <td>¥{{ c.minAmount }}</td>
        <td>{{ c.usedQty || 0 }}</td>
        <td :class="{ 'text-red': typeof remaining(c) === 'number' && (remaining(c) as number) < 10 }">
          {{ remaining(c) }}
        </td>
        <td class="text-sm">{{ c.startTime?.slice(0,10) }} ~ {{ c.endTime?.slice(0,10) }}</td>
        <td>
          <button class="btn btn-sm btn-outline" @click="openEdit(c)">编辑</button>
          <button class="btn btn-sm btn-outline" @click="remove(c.id)">删除</button>
        </td>
      </tr>
    </tbody>
  </table>
  <div v-else class="empty"><p>暂无优惠券</p></div>

  <div v-if="showForm" class="modal-mask" @click.self="showForm=false">
    <div class="modal card">
      <h3>{{ editId ? '编辑发放数量' : '新增优惠券' }}</h3>
      <template v-if="editId">
        <label>名称</label><p style="margin:0 0 12px;color:var(--text);font-weight:600">{{ form.name }}</p>
        <label>发放数量 <span style="font-weight:400;color:var(--text-secondary)">（0=不限）</span></label><input v-model.number="form.totalQty" type="number" />
      </template>
      <template v-else>
        <label>名称</label><input v-model="form.name" placeholder="618满减券" />
        <label>类型</label><select v-model.number="form.type" style="width:100%;padding:8px;border:1px solid var(--border-dark);border-radius:var(--radius-sm)"><option :value="1">满减</option><option :value="2">折扣</option></select>
        <label>面值（满减填金额，折扣填0~1如0.8=8折）</label><input v-model.number="form.value" type="number" step="0.01" />
        <label>最低消费</label><input v-model.number="form.minAmount" type="number" />
        <label>开始时间</label><input v-model="form.startTime" type="datetime-local" />
        <label>结束时间</label><input v-model="form.endTime" type="datetime-local" />
        <label>发放数量 <span style="font-weight:400;color:var(--text-secondary)">（0=不限）</span></label><input v-model.number="form.totalQty" type="number" />
      </template>
      <div class="modal-actions"><button class="btn btn-outline" @click="showForm=false">取消</button><button class="btn btn-primary" @click="save">保存</button></div>
    </div>
  </div>
</template>

<style scoped>
.table { width: 100%; border-collapse: collapse; background: #fff; border-radius: var(--radius); overflow: hidden; }
.table th, .table td { padding: 10px 14px; text-align: left; border-bottom: 1px solid var(--border); font-size: 0.88rem; }
.table th { background: #fafafa; font-weight: 600; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 200; display: flex; align-items: center; justify-content: center; }
.modal { width: 460px; max-width: 90vw; }
.modal h3 { margin-bottom: 16px; }
.modal label { display: block; font-size: 0.82rem; color: var(--text-secondary); margin: 8px 0 4px; }
.modal input, .modal select { width: 100%; padding: 8px 12px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); font-size: 0.88rem; outline: none; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.text-red { color: var(--primary); font-weight: 600; }
</style>
