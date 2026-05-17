<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { SkuVO } from '@/types'

const props = defineProps<{ skus: SkuVO[]; modelValue: number | null; specNames?: string }>()
const emit = defineEmits(['update:modelValue'])

// 解析所有 SKU 的名称，提取维度值
interface SpecDim { name: string; values: string[] }
const dimensionNames = computed(() => (props.specNames || '').split(',').map(s => s.trim()).filter(Boolean))

const dimensions = computed<SpecDim[]>(() => {
  const activeSkus = props.skus.filter(s => s.status === 1)
  if (!activeSkus.length) return []

  // 取第一个在售 SKU，按 / 分割看有几个维度
  const firstParts = activeSkus[0].name.split('/')
  if (firstParts.length < 2) return []

  const names = dimensionNames.value
  // 收集每个维度的唯一值（保持顺序）
  const dims: SpecDim[] = firstParts.map((_, i) => ({ name: names[i] || '', values: [] as string[] }))
  const seen: Set<string>[] = firstParts.map(() => new Set())

  for (const sku of activeSkus) {
    const parts = sku.name.split('/')
    for (let i = 0; i < dims.length && i < parts.length; i++) {
      const val = parts[i].trim()
      if (!seen[i].has(val)) {
        seen[i].add(val)
        dims[i].values.push(val)
      }
    }
  }
  return dims
})

// 已选维度值
const selected = ref<string[]>([])

// 初始化选择（编辑回填）
watch(() => props.modelValue, (val) => {
  if (val) {
    const sku = props.skus.find(s => s.id === val)
    if (sku) {
      selected.value = sku.name.split('/').map(v => v.trim())
    }
  }
}, { immediate: true })

watch(dimensions, (dims) => {
  if (!dims.length) { selected.value = []; return }
  // 如果已有选择且匹配当前维度数，不覆盖
  if (selected.value.length === dims.length && selected.value.some(v => v)) return
  // 默认选中每维第一个值
  const sel = dims.map(d => d.values[0] || '')
  const targetName = sel.join('/')
  if (props.skus.some(s => s.status === 1 && s.name === targetName)) {
    selected.value = sel
  } else {
    selected.value = dims.map(() => '')
  }
}, { immediate: true })

// 根据当前选择匹配 SKU
const matchedSku = computed<SkuVO | null>(() => {
  if (!dimensions.value.length || selected.value.some(v => !v)) return null
  const targetName = selected.value.join('/')
  return props.skus.find(s => s.status === 1 && s.name === targetName) || null
})

// 更新父组件
watch(matchedSku, (sku) => {
  emit('update:modelValue', sku?.id ?? null)
})

// 判断某个维度值是否可选（存在匹配的 SKU）
function isAvailable(dimIndex: number, val: string): boolean {
  const testSelected = [...selected.value]
  testSelected[dimIndex] = val
  const targetName = testSelected.join('/')
  return props.skus.some(s => s.status === 1 && s.name === targetName)
}

function selectVal(dimIndex: number, val: string) {
  if (!isAvailable(dimIndex, val)) return
  const newSel = [...selected.value]
  // 点击已选中的取消
  if (newSel[dimIndex] === val) {
    newSel[dimIndex] = ''
  } else {
    newSel[dimIndex] = val
  }
  selected.value = newSel
}
</script>

<template>
  <div v-if="dimensions.length" class="sku-grid">
    <div v-for="(dim, di) in dimensions" :key="di" class="sku-dim">
      <span class="dim-label">{{ dim.name || '规格' + (di + 1) }}：</span>
      <div class="dim-values">
        <span
          v-for="val in dim.values" :key="val"
          :class="[
            'dim-item',
            { active: selected[di] === val, disabled: !isAvailable(di, val) }
          ]"
          @click="selectVal(di, val)"
        >{{ val }}</span>
      </div>
    </div>
  </div>
  <!-- 没有复合维度时降级为简单列表 -->
  <div v-else class="sku-list">
    <span v-for="sku in skus" :key="sku.id"
      :class="['sku-item', { active: modelValue === sku.id, disabled: sku.status === 0 }]"
      @click="sku.status !== 0 && emit('update:modelValue', sku.id)"
    >
      {{ sku.name }}<span class="sku-price">¥{{ sku.price }}</span>
      <span v-if="sku.status === 0" class="sku-off">已下架</span>
    </span>
  </div>
</template>


<style scoped>
/* 多维选择 */
.sku-grid { display: flex; flex-direction: column; gap: 12px; }
.sku-dim { display: flex; align-items: flex-start; gap: 8px; }
.dim-label { font-size: 0.88rem; color: var(--text-secondary); white-space: nowrap; padding-top: 5px; min-width: 45px; }
.dim-values { display: flex; flex-wrap: wrap; gap: 8px; }
.dim-item {
  padding: 6px 16px; border: 1px solid var(--border-dark); border-radius: var(--radius);
  cursor: pointer; font-size: 0.85rem; transition: all 0.2s; user-select: none;
}
.dim-item:hover:not(.disabled) { border-color: var(--primary); }
.dim-item.active { border-color: var(--primary); background: rgba(255,71,87,0.06); color: var(--primary); font-weight: 600; }
.dim-item.disabled { opacity: 0.3; cursor: not-allowed; }

/* 简单列表（降级） */
.sku-list { display: flex; flex-wrap: wrap; gap: 8px; }
.sku-item {
  padding: 8px 16px; border: 1px solid var(--border-dark); border-radius: var(--radius);
  cursor: pointer; font-size: 0.88rem; display: flex; align-items: center; gap: 6px; transition: all 0.2s;
}
.sku-item:hover:not(.disabled) { border-color: var(--primary); }
.sku-item.active { border-color: var(--primary); background: rgba(255,71,87,0.05); color: var(--primary); }
.sku-item.disabled { opacity: 0.4; cursor: not-allowed; text-decoration: line-through; }
.sku-price { color: var(--text-secondary); font-size: 0.8rem; }
.sku-off { color: var(--text-muted); font-size: 0.72rem; }
</style>
