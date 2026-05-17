<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { addressApi } from '@/api/address'
import { regionData } from '@/data/region'
import type { AddressVO } from '@/types'
import type { RegionNode } from '@/data/region'

const addresses = ref<AddressVO[]>([])
const showForm = ref(false); const editId = ref<number | null>(null)
const form = ref({ receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })

const cities = ref<RegionNode[]>([])
const districts = ref<RegionNode[]>([])

watch(() => form.value.province, (p) => {
  form.value.city = ''
  form.value.district = ''
  districts.value = []
  if (!p) { cities.value = []; return }
  const prov = regionData.find(r => r.value === p)
  cities.value = prov?.children || []
  if (cities.value.length === 1 && cities.value[0].value === p) {
    form.value.city = p
    districts.value = cities.value[0].children || []
  }
}, { flush: 'sync' })

watch(() => form.value.city, (c) => {
  form.value.district = ''
  if (!c) { districts.value = []; return }
  const city = cities.value.find(r => r.value === c)
  districts.value = city?.children || []
}, { flush: 'sync' })

onMounted(() => load())
async function load() { const res: any = await addressApi.list(); addresses.value = res.data || [] }

function openAdd() {
  editId.value = null
  form.value = { receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 }
  cities.value = []; districts.value = []
  showForm.value = true
}

function openEdit(a: AddressVO) {
  editId.value = a.id
  form.value = { receiver: a.receiver, phone: a.phone, province: '', city: '', district: '', detail: a.detail, isDefault: a.isDefault }
  // 先重置级联，再逐步赋值触发 watch
  form.value.province = a.province || ''
  // watch(province) 已触发，cities 已加载
  form.value.city = a.city || ''
  // watch(city) 已触发，districts 已加载
  form.value.district = a.district || ''
  showForm.value = true
}

async function save() {
  if (!form.value.receiver || !form.value.phone || !form.value.province || !form.value.city || !form.value.district || !form.value.detail) { alert('请填写完整信息'); return }
  try {
    if (editId.value) { await addressApi.update(editId.value, form.value) }
    else { await addressApi.add(form.value) }
    showForm.value = false; await load()
  } catch (e: any) { alert(e.message) }
}
async function remove(id: number) { if (confirm('确定删除？')) { await addressApi.remove(id); await load() } }
async function setDefault(id: number) { await addressApi.setDefault(id); await load() }
</script>

<template>
  <div class="flex-between" style="margin-bottom:16px">
    <h1 class="page-title" style="margin-bottom:0">收货地址</h1>
    <button class="btn btn-primary btn-sm" @click="openAdd">新增地址</button>
  </div>
  <div v-if="!addresses.length" class="empty"><div class="empty-icon">📍</div><p>暂无地址</p></div>
  <div v-else class="addr-list">
    <div v-for="a in addresses" :key="a.id" class="addr-card card">
      <div class="flex-between">
        <div>
          <b>{{ a.receiver }}</b> <span class="text-sm text-secondary">{{ a.phone }}</span>
          <span v-if="a.isDefault" class="tag tag-red" style="margin-left:8px">默认</span>
        </div>
        <div class="actions">
          <button class="btn btn-sm btn-outline" @click="setDefault(a.id)" v-if="!a.isDefault">设为默认</button>
          <button class="btn btn-sm btn-outline" @click="openEdit(a)">编辑</button>
          <button class="btn btn-sm btn-outline" @click="remove(a.id)">删除</button>
        </div>
      </div>
      <p class="text-sm text-secondary" style="margin-top:6px">{{ a.province }}{{ a.city }}{{ a.district }} {{ a.detail }}</p>
    </div>
  </div>

  <div v-if="showForm" class="modal-mask" @click.self="showForm = false">
    <div class="modal card">
      <h3>{{ editId ? '编辑' : '新增' }}地址</h3>
      <input v-model="form.receiver" placeholder="收件人" />
      <input v-model="form.phone" placeholder="电话" />
      <div class="row">
        <select v-model="form.province">
          <option value="">选择省</option>
          <option v-for="p in regionData" :key="p.value" :value="p.value">{{ p.label }}</option>
        </select>
        <select v-model="form.city" :disabled="!cities.length">
          <option value="">选择市</option>
          <option v-for="c in cities" :key="c.value" :value="c.value">{{ c.label }}</option>
        </select>
        <select v-model="form.district" :disabled="!districts.length">
          <option value="">选择区</option>
          <option v-for="d in districts" :key="d.value" :value="d.value">{{ d.label }}</option>
        </select>
      </div>
      <input v-model="form.detail" placeholder="详细地址" />
      <div class="modal-actions">
        <button class="btn btn-outline" @click="showForm = false">取消</button>
        <button class="btn btn-primary" @click="save">保存</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.addr-list { display: flex; flex-direction: column; gap: 10px; }
.actions { display: flex; gap: 8px; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 200;
  display: flex; align-items: center; justify-content: center; }
.modal { width: 420px; max-width: 90vw; }
.modal h3 { margin-bottom: 16px; }
.modal input, .modal select { width: 100%; padding: 10px 12px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); outline: none; margin-bottom: 10px; font-size: 0.88rem; background: #fff; }
.modal input:focus, .modal select:focus { border-color: var(--primary); }
.modal select:disabled { background: #f5f5f5; color: #999; }
.row { display: flex; gap: 8px; }
.row select { flex: 1; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 10px; }
</style>
