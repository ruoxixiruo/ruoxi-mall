<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const categories = ref<any[]>([])
const showForm = ref(false); const editId = ref<number | null>(null)
const form = ref({ name: '', parentId: 0, sortOrder: 0 })

// 带缩进的父级选项（排除自身，避免循环引用）
function buildParentOptions(selfId: number) {
  const result: { id: number; label: string }[] = [{ id: 0, label: '无（顶级分类）' }]
  function walk(parentId: number, depth: number) {
    const children = categories.value.filter(c => (c.parentId || 0) === parentId && c.id !== selfId)
    for (const c of children) {
      result.push({ id: c.id, label: '　'.repeat(depth) + c.name })
      walk(c.id, depth + 1)
    }
  }
  walk(0, 0)
  return result
}

// 获取分类完整路径
function catPath(cat: any): string {
  const parts: string[] = [cat.name]
  let current = cat
  while (current?.parentId) {
    const parent = categories.value.find(p => p.id === current.parentId)
    if (!parent) break
    parts.unshift(parent.name)
    current = parent
  }
  return parts.join(' > ')
}

onMounted(() => load())
async function load() { const res: any = await adminApi.listCategories(); categories.value = res.data || [] }
function openCreate() { editId.value = null; form.value = { name: '', parentId: 0, sortOrder: 0 }; showForm.value = true }
function openEdit(c: any) { editId.value = c.id; form.value = { name: c.name, parentId: c.parentId || 0, sortOrder: c.sortOrder || 0 }; showForm.value = true }
async function save() {
  if (editId.value) await adminApi.updateCategory(editId.value, form.value)
  else await adminApi.createCategory(form.value)
  showForm.value = false; load()
}
async function remove(id: number) { if (confirm('确定删除？')) { await adminApi.deleteCategory(id); load() } }
</script>

<template>
  <div class="flex-between" style="margin-bottom:16px">
    <h1 class="page-title" style="margin:0">分类管理</h1>
    <button class="btn btn-primary btn-sm" @click="openCreate">新增分类</button>
  </div>
  <table class="table" v-if="categories.length">
    <thead><tr><th>ID</th><th>名称</th><th>父级</th><th>排序</th><th>操作</th></tr></thead>
    <tbody>
      <tr v-for="c in categories" :key="c.id">
        <td>{{ c.id }}</td><td class="cat-name">{{ c.name }}</td><td class="text-sm">{{ catPath(c) }}</td><td>{{ c.sortOrder }}</td>
        <td>
          <button class="btn btn-sm btn-outline" @click="openEdit(c)">编辑</button>
          <button class="btn btn-sm btn-outline" @click="remove(c.id)">删除</button>
        </td>
      </tr>
    </tbody>
  </table>

  <div v-if="showForm" class="modal-mask" @click.self="showForm=false">
    <div class="modal card">
      <h3>{{ editId ? '编辑' : '新增' }}分类</h3>
      <label>名称</label><input v-model="form.name" />
      <label>父级分类</label>
      <select v-model.number="form.parentId" style="width:100%;padding:8px;border:1px solid var(--border-dark);border-radius:var(--radius-sm)">
        <option v-for="c in buildParentOptions(editId || 0)" :key="c.id" :value="c.id">{{ c.label }}</option>
      </select>
      <label>排序</label><input v-model.number="form.sortOrder" type="number" />
      <div class="modal-actions"><button class="btn btn-outline" @click="showForm=false">取消</button><button class="btn btn-primary" @click="save">保存</button></div>
    </div>
  </div>
</template>

<style scoped>
.table { width: 100%; border-collapse: collapse; background: #fff; border-radius: var(--radius); overflow: hidden; }
.table th, .table td { padding: 10px 14px; text-align: left; border-bottom: 1px solid var(--border); font-size: 0.88rem; }
.table th { background: #fafafa; font-weight: 600; }
.modal-mask { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 200; display: flex; align-items: center; justify-content: center; }
.modal { width: 400px; max-width: 90vw; }
.modal h3 { margin-bottom: 16px; }
.modal label { display: block; font-size: 0.82rem; color: var(--text-secondary); margin: 8px 0 4px; }
.modal input { width: 100%; padding: 8px 12px; border: 1px solid var(--border-dark); border-radius: var(--radius-sm); font-size: 0.88rem; outline: none; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
</style>
