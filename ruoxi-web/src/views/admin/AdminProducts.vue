<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { adminApi } from '@/api/admin'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import type { ProductVO } from '@/types'

const products = ref<ProductVO[]>([])
const categories = ref<any[]>([])

// 带缩进的分类选项
function buildCatOptions(): { id: number; label: string }[] {
  const result: { id: number; label: string }[] = []
  function walk(parentId: number, depth: number) {
    const children = categories.value.filter(c => (c.parentId || 0) === parentId)
    for (const c of children) {
      result.push({ id: c.id, label: '　'.repeat(depth) + c.name })
      walk(c.id, depth + 1)
    }
  }
  walk(0, 0)
  return result
}
const showForm = ref(false); const editId = ref<number | null>(null)
const form = ref({ categoryId: 1, name: '', description: '', detailHtml: '', price: 0, stock: 0, imageUrl: '', specNames: '', skus: [] as any[], images: [] as any[] })
const quillRef = ref()

// Quill 初始化后，自定义图片上传
function onQuillReady(quill: any) {
  const toolbar = quill.getModule('toolbar')
  if (toolbar) {
    toolbar.addHandler('image', () => {
      const input = document.createElement('input')
      input.type = 'file'; input.accept = 'image/*'
      input.onchange = async () => {
        const file = input.files?.[0]
        if (!file) return
        try {
          const res: any = await adminApi.uploadImage(file, 'detail')
          const url = res.data || res
          const range = quill.getSelection(true)
          quill.insertEmbed(range.index, 'image', url)
          quill.setSelection(range.index + 1)
        } catch { alert('图片上传失败') }
      }
      input.click()
    })
  }
}

// 图片网格：每个槽位 { url, file }
const MAX_IMAGES = 5
const imageSlots = ref<{ url: string; uploading: boolean }[]>(
  Array.from({ length: MAX_IMAGES }, () => ({ url: '', uploading: false }))
)

// 规格维度定义
const specGroups = ref<{ name: string; values: string }[]>([])

onMounted(async () => { load(); const res: any = await adminApi.listCategories(); categories.value = res.data || [] })
async function load() { const res: any = await adminApi.listProducts({ page: 1, size: 50 }); products.value = res.data?.records || [] }

function resetImageSlots() {
  imageSlots.value = Array.from({ length: MAX_IMAGES }, () => ({ url: '', uploading: false }))
}

function openCreate() {
  editId.value = null
  form.value = { categoryId: 0, name: '', description: '', detailHtml: '', price: 0, stock: 0, imageUrl: '', specNames: '', skus: [], images: [] }
  resetImageSlots()
  specGroups.value = [{ name: '', values: '' }]
  showForm.value = true
}

function openEdit(p: any) {
  editId.value = p.id
  form.value = {
    categoryId: p.categoryId || 0, name: p.name || '', description: '', detailHtml: p.detailHtml || '',
    price: p.price || 0, stock: p.stock || 0, imageUrl: p.imageUrl || '', specNames: p.specNames || '',
    skus: (p.skus || []).map((s: any) => ({ name: s.name, price: s.price, stock: s.stock, skuCode: s.skuCode || '', imageUrl: s.imageUrl || '' })),
    images: []
  }
  resetImageSlots()
  if (p.images && p.images.length) {
    p.images.forEach((img: any, i: number) => {
      if (i < MAX_IMAGES) imageSlots.value[i].url = img.imageUrl
    })
  }
  buildImagesFromSlots()
  // 从已有 SKU 反推属性维度
  const skus = p.skus || []
  const names = (p.specNames || '').split(',').map((s: string) => s.trim()).filter(Boolean)
  if (skus.length && skus[0].name.includes('/')) {
    const dimCount = skus[0].name.split('/').length
    const dimValues: string[][] = Array.from({ length: dimCount }, () => [])
    const seen: Set<string>[] = Array.from({ length: dimCount }, () => new Set())
    for (const s of skus) {
      const parts = s.name.split('/')
      for (let i = 0; i < dimCount && i < parts.length; i++) {
        const v = parts[i].trim()
        if (v && !seen[i].has(v)) {
          seen[i].add(v)
          dimValues[i].push(v)
        }
      }
    }
    specGroups.value = dimValues.map((vals, i) => ({ name: names[i] || '', values: vals.join(',') }))
  } else {
    specGroups.value = []
  }
  showForm.value = true
}

// 上传单张图片到槽位
async function onSlotFileChange(e: Event, slotIndex: number) {
  const input = e.target as HTMLInputElement
  if (!input.files || !input.files[0]) return
  const file = input.files[0]
  imageSlots.value[slotIndex].uploading = true
  try {
    const res: any = await adminApi.uploadImage(file, 'product')
    imageSlots.value[slotIndex].url = res.data || res
    buildImagesFromSlots()
  } finally {
    imageSlots.value[slotIndex].uploading = false
    input.value = ''
  }
}

function removeSlotImage(slotIndex: number) {
  imageSlots.value[slotIndex].url = ''
  buildImagesFromSlots()
}

// 从槽位构建 form.images 和 form.imageUrl
function buildImagesFromSlots() {
  const imgs: any[] = []
  imageSlots.value.forEach((slot, i) => {
    if (slot.url) {
      imgs.push({ imageUrl: slot.url, isMain: imgs.length === 0 ? 1 : 0, sortOrder: i })
    }
  })
  form.value.images = imgs
  form.value.imageUrl = imgs.length > 0 ? imgs[0].imageUrl : ''
}

// 批量价格库存
const batchPrice = ref('')
const batchStock = ref('')
function applyBatch() {
  const p = Number(batchPrice.value)
  const s = Number(batchStock.value)
  if (!isNaN(p) || !isNaN(s)) {
    form.value.skus.forEach(sku => {
      if (!isNaN(p)) sku.price = p
      if (!isNaN(s)) sku.stock = s
    })
    batchPrice.value = ''
    batchStock.value = ''
  }
}

// 规格维度
function addSpecGroup() { specGroups.value.push({ name: '', values: '' }) }
function removeSpecGroup(i: number) { specGroups.value.splice(i, 1) }

// 属性变化时自动生成规格组合
let genTimer: ReturnType<typeof setTimeout> | null = null
watch(specGroups, () => {
  if (genTimer) clearTimeout(genTimer)
  genTimer = setTimeout(() => generateSkus(), 400)
}, { deep: true })

function generateSkus() {
  const groups = specGroups.value
    .filter(g => g.name.trim() && g.values.trim())
    .map(g => ({ name: g.name.trim(), values: g.values.split(',').map(v => v.trim()).filter(v => v) }))

  if (groups.length === 0) return

  // 保存旧 SKU 的价格/库存
  const oldMap = new Map(form.value.skus.map(s => [s.name, { price: s.price, stock: s.stock, skuCode: s.skuCode }]))

  let combinations: string[][] = [[]]
  for (const g of groups) {
    const next: string[][] = []
    for (const combo of combinations) {
      for (const val of g.values) {
        next.push([...combo, val])
      }
    }
    combinations = next
  }

  form.value.specNames = groups.map(g => g.name).join(',')
  form.value.skus = combinations.map(combo => {
    const name = combo.join('/')
    const old = oldMap.get(name)
    return {
      name,
      price: old ? old.price : 0,
      stock: old ? old.stock : 0,
      skuCode: old ? old.skuCode : '',
      imageUrl: old ? old.imageUrl || '' : ''
    }
  })
}

function addSku() { form.value.skus.push({ name: '', price: 0, stock: 0, skuCode: '', imageUrl: '' }) }

async function onSkuImage(e: Event, skuIndex: number) {
  const input = e.target as HTMLInputElement
  if (!input.files || !input.files[0]) return
  try {
    const res: any = await adminApi.uploadImage(input.files[0], 'sku')
    form.value.skus[skuIndex].imageUrl = res.data || res
  } catch { /* ignore */ }
  input.value = ''
}

function removeSku(i: number) {
  if (form.value.skus.length <= 1) return
  form.value.skus.splice(i, 1)
}

async function save() {
  // 保存前从槽位同步图片数据到表单
  buildImagesFromSlots()
  const fd = new FormData()
  fd.append('data', new Blob([JSON.stringify(form.value)], { type: 'application/json' }))
  if (editId.value) await adminApi.updateProduct(editId.value, fd)
  else await adminApi.createProduct(fd)
  showForm.value = false; load()
}

const confirmVisible = ref(false); const confirmId = ref<number | null>(null)
function showConfirm(id: number) { confirmId.value = id; confirmVisible.value = true }
async function doDelete() {
  if (confirmId.value) { await adminApi.deleteProduct(confirmId.value); load() }
  confirmVisible.value = false; confirmId.value = null
}
async function toggleProduct(p: any) {
  const newStatus = p.status === 1 ? 0 : 1
  await adminApi.toggleProductStatus(p.id, newStatus); load()
}
async function toggleSku(p: any, sku: any) {
  const newStatus = sku.status === 1 ? 0 : 1
  await adminApi.toggleSkuStatus(sku.id, newStatus); load()
}
</script>

<template>
  <div class="flex-between" style="margin-bottom:16px">
    <h1 class="page-title" style="margin:0">商品管理</h1>
    <button class="btn btn-primary btn-sm" @click="openCreate">新增商品</button>
  </div>
  <table class="table" v-if="products.length">
    <thead><tr><th>ID</th><th>标题</th><th>价格</th><th>库存</th><th>状态</th><th>操作</th></tr></thead>
    <tbody>
      <tr v-for="p in products" :key="p.id">
        <td>{{ p.id }}</td><td>{{ p.name }}</td>
        <td>¥{{ p.price }}</td><td>{{ p.stock }}</td>
        <td>
          <span :class="['tag', p.status === 1 ? 'tag-green' : 'tag-red']">{{ p.status === 1 ? '上架' : '下架' }}</span>
        </td>
        <td>
          <button class="btn btn-sm btn-outline" @click="toggleProduct(p)">{{ p.status === 1 ? '下架' : '上架' }}</button>
          <button class="btn btn-sm btn-outline" @click="openEdit(p)">编辑</button>
          <button class="btn btn-sm btn-outline" @click="showConfirm(p.id)">删除</button>
        </td>
      </tr>
      <template v-for="p in products" :key="'sku-'+p.id">
        <tr v-for="sku in p.skus" :key="'s-'+sku.id" style="background:#fafafa">
          <td colspan="2" style="padding-left:28px">└ SKU: {{ sku.name }}</td>
          <td>¥{{ sku.price }}</td><td>{{ sku.stock }}</td>
          <td>
            <span :class="['tag', sku.status === 1 ? 'tag-green' : 'tag-red']">{{ sku.status === 1 ? '上架' : '下架' }}</span>
          </td>
          <td>
            <button class="btn btn-sm btn-outline" @click="toggleSku(p, sku)">{{ sku.status === 1 ? '下架' : '上架' }}</button>
          </td>
        </tr>
      </template>
    </tbody>
  </table>
  <div v-else class="empty"><p>暂无商品，点击右上角新增</p></div>

  <div v-if="showForm" class="modal-mask" @click.self="showForm=false">
    <div class="modal card" style="max-height:85vh;overflow-y:auto">
      <h3>{{ editId ? '编辑' : '新增' }}商品</h3>
      <label>标题</label><input v-model="form.name" maxlength="60" placeholder="商品标题，不超过60个字符" />
      <label>分类</label>
      <select v-model.number="form.categoryId" style="width:100%;padding:8px;border:1px solid var(--border-dark);border-radius:var(--radius-sm)">
        <option v-for="c in buildCatOptions()" :key="c.id" :value="c.id">{{ c.label }}</option>
      </select>

      <!-- 主图网格上传 -->
      <label>商品图片 <span style="font-weight:400;color:var(--text-secondary)">（第一张为主图，点击上传）</span></label>
      <div class="image-grid">
        <div
          v-for="(slot, i) in imageSlots"
          :key="i"
          class="image-slot"
          :class="{ 'has-image': slot.url, 'is-uploading': slot.uploading }"
        >
          <!-- 已有图片 -->
          <template v-if="slot.url">
            <img :src="slot.url" class="slot-img" />
            <div class="slot-overlay">
              <label class="slot-replace-btn">
                替换
                <input type="file" accept="image/*" @change="onSlotFileChange($event, i)" hidden />
              </label>
              <button class="slot-remove-btn" @click="removeSlotImage(i)">×</button>
            </div>
            <span v-if="i === 0" class="slot-badge">主图</span>
            <span v-if="slot.uploading" class="slot-loading">上传中…</span>
          </template>
          <!-- 空槽位 -->
          <template v-else>
            <label class="slot-add">
              <input type="file" accept="image/*" @change="onSlotFileChange($event, i)" hidden />
              <span class="slot-plus">+</span>
              <span v-if="i === 0" class="slot-main-hint">主图</span>
            </label>
          </template>
        </div>
      </div>

      <!-- SKU 规格属性 -->
      <div style="margin-top:16px">
        <div class="flex-between" style="margin-bottom:8px">
          <label style="margin:0;font-weight:600">规格属性 <span style="font-weight:400;color:var(--text-secondary);font-size:0.78rem">（自动生成组合）</span></label>
          <button class="btn btn-sm btn-outline" @click="addSpecGroup">+ 属性</button>
        </div>
        <div class="spec-hint">填写属性名和可选值（逗号分隔），自动生成规格组合</div>
        <div v-for="(g, i) in specGroups" :key="i" class="spec-group-row">
          <input v-model="g.name" placeholder="属性名（如: 尺寸）" class="spec-name" />
          <input v-model="g.values" placeholder="属性值（如: S,M,L）" class="spec-values" />
          <button class="btn btn-sm" style="color:#e74c3c;flex-shrink:0" @click="removeSpecGroup(i)" v-if="specGroups.length > 1">×</button>
        </div>
      </div>

      <!-- SKU 列表 -->
      <div v-if="form.skus.length" style="margin-top:12px">
        <div class="flex-between" style="margin-bottom:6px">
          <label style="margin:0">SKU 明细</label>
          <div style="display:flex;gap:6px">
            <span style="font-size:0.72rem;color:var(--text-secondary);align-self:center">共 {{ form.skus.length }} 个SKU</span>
            <button v-if="editId" class="btn btn-sm btn-outline" @click="addSku">+ 添加</button>
          </div>
        </div>
        <!-- 批量填写 -->
        <div class="sku-row batch-row">
          <input v-model="batchPrice" type="number" step="0.01" placeholder="批量价格" @keyup.enter="applyBatch" />
          <input v-model="batchStock" type="number" placeholder="批量库存" @keyup.enter="applyBatch" />
          <button class="btn btn-sm btn-outline" style="flex-shrink:0;white-space:nowrap;font-size:0.72rem" @click="applyBatch">应用全部</button>
        </div>
        <div class="sku-header">
          <span class="sku-label" style="flex:2">规格名</span>
          <span class="sku-label" style="width:44px;text-align:center">图片</span>
          <span class="sku-label">价格 (¥)</span>
          <span class="sku-label">库存</span>
          <span style="width:44px"></span>
        </div>
        <div v-for="(sku, i) in form.skus" :key="i" class="sku-row">
          <input v-model="sku.name" style="flex:2" />
          <label class="sku-img-btn">
            <input type="file" accept="image/*" @change="onSkuImage($event, i)" hidden />
            <img v-if="sku.imageUrl" :src="sku.imageUrl" class="sku-thumb" />
            <span v-else class="sku-plus">+</span>
          </label>
          <input v-model.number="sku.price" type="number" step="0.01" />
          <input v-model.number="sku.stock" type="number" />
          <button class="btn btn-sm" style="color:#e74c3c;border-color:#e74c3c;flex-shrink:0;width:44px" @click="removeSku(i)">删除</button>
        </div>
      </div>
      <div v-else style="font-size:0.78rem;color:var(--text-secondary);padding:4px 0">暂无SKU</div>

      <label style="margin-top:16px">详情</label>
      <QuillEditor
        ref="quillRef"
        v-model:content="form.detailHtml"
        contentType="html"
        theme="snow"
        toolbar="full"
        @ready="onQuillReady"
        style="height:240px;margin-bottom:50px"
      />

      <div class="modal-actions">
        <button class="btn btn-outline" @click="showForm=false">取消</button>
        <button class="btn btn-primary" @click="save">保存</button>
      </div>
    </div>
  </div>

  <div v-if="confirmVisible" class="modal-mask" @click.self="confirmVisible=false">
    <div class="confirm-box card">
      <div class="confirm-icon">!</div>
      <h3 style="margin:12px 0 4px">确认下架</h3>
      <p style="font-size:0.85rem;color:var(--text-secondary);margin:0 0 20px">下架后商品将不在前台展示，可在管理后台重新上架</p>
      <div class="modal-actions" style="justify-content:center">
        <button class="btn btn-outline" @click="confirmVisible=false">取消</button>
        <button class="btn btn-danger" @click="doDelete">确认下架</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.table { width: 100%; border-collapse: collapse; background: #fff; border-radius: var(--radius); overflow: hidden; }
.table th, .table td { padding: 10px 14px; text-align: left; border-bottom: 1px solid var(--border); font-size: 0.88rem; }
.table th { background: #fafafa; font-weight: 600; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 200; display: flex; align-items: center; justify-content: center; }
.modal { width: 600px; max-width: 92vw; }
.modal h3 { margin-bottom: 16px; }
.modal label { display: block; font-size: 0.82rem; color: var(--text-secondary); margin: 8px 0 4px; }
.modal input:not(.sku-row input):not(.spec-group-row input) { width: 100%; padding: 8px 12px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); font-size: 0.88rem; outline: none; box-sizing: border-box; }
.modal input:focus { border-color: var(--primary); }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.confirm-box { text-align: center; padding: 28px 32px 24px; width: 380px; max-width: 85vw; }
.confirm-icon { width: 44px; height: 44px; border-radius: 50%; background: #fef0f0; color: #e74c3c; font-size: 22px; font-weight: 700; display: flex; align-items: center; justify-content: center; margin: 0 auto; border: 3px solid #fde2e2; }
.btn-danger { padding: 8px 20px; border-radius: var(--radius-sm); border: none; background: #e74c3c; color: #fff; font-size: 0.85rem; cursor: pointer; }
.btn-danger:hover { background: #c0392b; }

/* 图片网格 */
.image-grid { display: flex; gap: 10px; flex-wrap: wrap; }
.image-slot {
  width: 88px; height: 88px; border: 2px dashed var(--border-dark); border-radius: 8px;
  position: relative; overflow: hidden; cursor: pointer; transition: border-color 0.2s;
  background: #fafafa; flex-shrink: 0;
}
.image-slot:hover { border-color: var(--primary); }
.image-slot.has-image { border-style: solid; border-color: var(--border); }
.image-slot.is-uploading { opacity: 0.6; }

.slot-add { display: flex; flex-direction: column; align-items: center; justify-content: center; width: 100%; height: 100%; cursor: pointer; }
.slot-plus { font-size: 28px; color: var(--text-secondary); line-height: 1; }
.slot-main-hint { font-size: 0.65rem; color: var(--text-secondary); margin-top: 2px; }

.slot-img { width: 100%; height: 100%; object-fit: cover; }
.slot-overlay {
  position: absolute; inset: 0; background: rgba(0,0,0,0.45);
  display: flex; align-items: center; justify-content: center; gap: 8px; opacity: 0; transition: opacity 0.2s;
}
.image-slot:hover .slot-overlay { opacity: 1; }

.slot-replace-btn, .slot-remove-btn {
  padding: 4px 10px; border-radius: 4px; border: none; font-size: 0.72rem; cursor: pointer; color: #fff;
}
.slot-replace-btn { background: rgba(255,255,255,0.25); }
.slot-remove-btn { background: rgba(231,76,60,0.8); font-size: 1rem; padding: 2px 8px; }
.slot-replace-btn:hover { background: rgba(255,255,255,0.4); }
.slot-remove-btn:hover { background: #c0392b; }

.slot-badge {
  position: absolute; top: 0; left: 0; padding: 2px 6px; background: var(--primary); color: #fff;
  font-size: 0.62rem; border-radius: 0 0 6px 0; font-weight: 600;
}
.slot-loading {
  position: absolute; bottom: 0; left: 0; right: 0; background: rgba(0,0,0,0.6); color: #fff;
  text-align: center; font-size: 0.62rem; padding: 2px 0;
}

/* SKU */
.sku-header { display: flex; gap: 6px; margin-bottom: 4px; padding: 0 2px; }
.sku-header .sku-label { flex: 1; min-width: 0; font-size: 0.7rem; color: var(--text-secondary); }
.sku-row { display: flex; gap: 6px; margin-bottom: 6px; align-items: center; }
.sku-row input { flex: 1; min-width: 0; padding: 7px 8px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); font-size: 0.82rem; outline: none; }
.sku-row input:focus { border-color: var(--primary); }
.sku-img-btn { width: 36px; height: 36px; border: 1px dashed var(--border-dark); border-radius: 4px;
  cursor: pointer; display: flex; align-items: center; justify-content: center; flex-shrink: 0; overflow: hidden; background: #fafafa; }
.sku-img-btn:hover { border-color: var(--primary); }
.sku-plus { font-size: 1.2rem; color: var(--text-secondary); line-height: 1; }
.sku-thumb { width: 100%; height: 100%; object-fit: cover; }
.spec-hint { font-size: 0.72rem; color: var(--text-secondary); margin-bottom: 8px; }
.spec-group-row { display: flex; gap: 8px; margin-bottom: 6px; align-items: center; }
.spec-group-row input { padding: 7px 10px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); font-size: 0.84rem; outline: none; }
.spec-group-row input:focus { border-color: var(--primary); }
.spec-group-row .spec-name { width: 140px; flex-shrink: 0; }
.spec-group-row .spec-values { flex: 1; }
</style>
