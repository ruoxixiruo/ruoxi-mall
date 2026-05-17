# CLAUDE.md — ruoxi-web 前端开发规范

## 项目信息

- **技术栈**: Vue 3 (Composition API) + TypeScript + Vite 5 + Pinia + Vue Router 4 + Axios
- **包管理器**: npm
- **路径别名**: `@/` → `src/`

---

## 命名规范

| 类别 | 规范 | 示例 |
|------|------|------|
| 组件文件 | PascalCase | `ProductCard.vue` |
| 页面文件 | PascalCase | `ProductDetail.vue` |
| TS 模块 | kebab-case 或 camelCase | `request.ts`, `user.ts` |
| Store | camelCase，暴露方法用 `useXxxStore` | `useCartStore` |
| 变量/函数 | camelCase | `fetchCart`, `selectedTotal` |
| 常量 | UPPER_SNAKE | `API_TIMEOUT` |
| CSS class | kebab-case | `.cart-item`, `.btn-primary` |
| 类型/接口 | PascalCase，VO 后缀 | `ProductVO`, `OrderVO` |

---

## 组件规范

```vue
<script setup lang="ts">
// 1. imports
import { ref, computed, onMounted } from 'vue'
import { productApi } from '@/api/product'

// 2. props & emits
const props = defineProps<{ productId: number }>()
const emit = defineEmits<{ (e: 'update', id: number): void }>()

// 3. reactive state
const loading = ref(false)
const data = ref<ProductVO | null>(null)

// 4. computed
const displayPrice = computed(() => data.value?.price ?? 0)

// 5. methods
async function load() { /* ... */ }

// 6. lifecycle
onMounted(() => load())
</script>

<template>
  <!-- 模板直接使用变量，无需 .value -->
</template>

<style scoped>
  /* 组件样式必须 scoped */
</style>
```

- 必须使用 `<script setup lang="ts">`
- 样式必须 `scoped`，全局样式放 `styles/global.css`
- Props 用 TypeScript 泛型，不用运行时 `defineProps({})`

---

## API 规范

```typescript
// api/product.ts
import request from './request'

export const productApi = {
  list: (params: Record<string, any>) => request.get('/product', { params }),
  detail: (id: number) => request.get(`/product/${id}`),
}
```

- 每个 API 模块导出命名对象 `xxxApi`
- 统一用 `request` 实例（已配置 baseURL、拦截器）
- 不直接在组件中写 axios 调用

---

## Store 规范 (Pinia)

```typescript
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token'))
  const isLoggedIn = computed(() => !!token.value)

  async function login(username: string, password: string) { /* ... */ }
  function logout() { /* ... */ }

  return { token, isLoggedIn, login, logout }
})
```

- 使用 Composition API 写法（`defineStore('id', () => {})`）
- State 用 `ref`，派生用 `computed`，操作用 `function`
- Store 内负责 API 调用 + 状态更新，组件只调用 Store 方法和读状态

---

## 路由规范

- 路由配置在 `router/index.ts`
- 页面用懒加载：`() => import('@/views/Home.vue')`
- 需登录的路由标 `meta: { auth: true }`
- 已登录禁访问的路由标 `meta: { guest: true }`
- 新加路由必须更新 `CLAUDE.md` 的页面清单

---

## TypeScript 规范

- 所有类型定义集中放在 `types/index.ts`
- 后端 VO 类型在前端保持同名
- 避免 `any`，API 返回值可用 `as any` 临时断言
- Props / Emits 必须显式声明类型

---

## CSS 规范

- 主题色、圆角、阴影统一用 `var(--xxx)`（定义在 `styles/variables.css`）
- 通用样式（`.btn`, `.card`, `.tag`, `.price`, `.empty`）放 `global.css`
- 页面布局优先使用 CSS Grid + flexbox
- 响应式用 `@media (max-width: 768px)` 断点

---

## 禁止事项

- ❌ 组件中直接 `axios.get('/api/xxx')`，必须通过 `api/` 层
- ❌ 硬编码 API 路径或后端地址
- ❌ `<style>` 无 `scoped`
- ❌ 在 `computed` 中执行副作用（API 调用、修改状态）
- ❌ Store 之间交叉引用造成循环依赖
- ❌ 提交 `console.log` 到代码库
- ❌ 页面文件不设 `<script setup lang="ts">`
