# Ruoxi Web — 电商前端

基于 **Vue 3 + TypeScript + Vite** 的 B2C 电商前端，对接 [ruoxi-api](../ruoxi-api) 后端 API。

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 框架 | Vue 3 (Composition API) | `<script setup lang="ts">` |
| 语言 | TypeScript | 严格模式 |
| 构建 | Vite 5 | HMR 热更新 |
| 路由 | Vue Router 4 | 懒加载 + 路由守卫 |
| 状态 | Pinia | user / cart 状态管理 |
| HTTP | Axios | JWT 自动注入 + 401 拦截 |
| 样式 | CSS Variables | 全局主题变量 |

## 快速开始

### 1. 环境要求

- Node.js 18+
- ruoxi-api 后端已启动（端口 8080）

### 2. 安装依赖

```bash
cd ruoxi-web
npm install
```

### 3. 启动开发服务器

```bash
npm run dev
```

访问 `http://localhost:5173`

> Vite 自动代理 `/api` 请求到 `http://localhost:8080`

## 项目结构

```
ruoxi-web/
├── index.html
├── vite.config.ts              # 代理配置
├── tsconfig.json
└── src/
    ├── main.ts                 # 入口
    ├── App.vue                 # 根组件
    ├── env.d.ts                # 类型声明
    ├── router/index.ts         # 路由 + 守卫
    ├── stores/
    │   ├── user.ts             # 用户登录态
    │   └── cart.ts             # 购物车
    ├── api/
    │   ├── request.ts          # Axios 实例
    │   ├── user.ts             # 用户 API
    │   ├── product.ts          # 商品 API
    │   ├── cart.ts             # 购物车 API
    │   ├── order.ts            # 订单 API
    │   ├── address.ts          # 地址 API
    │   ├── coupon.ts           # 优惠券 API
    │   └── payment.ts          # 支付 API
    ├── types/index.ts          # 全局类型
    ├── styles/
    │   ├── variables.css       # 主题变量
    │   └── global.css          # 全局样式
    ├── components/
    │   ├── AppHeader.vue       # 导航栏
    │   ├── ProductCard.vue     # 商品卡片
    │   └── SkuSelector.vue     # 规格选择器
    └── views/
        ├── Home.vue            # 首页（热门推荐）
        ├── Login.vue           # 登录
        ├── Register.vue        # 注册
        ├── ProductList.vue     # 商品列表
        ├── ProductDetail.vue   # 商品详情（SKU/主图/富文本）
        ├── Cart.vue            # 购物车
        ├── Checkout.vue        # 确认下单
        ├── Orders.vue          # 订单列表（状态筛选）
        ├── OrderDetail.vue     # 订单详情
        ├── Address.vue         # 地址管理
        ├── Coupons.vue         # 优惠券
        └── Profile.vue         # 个人中心（含地址/订单入口）
```

## 页面路由

| 路由 | 页面 | 认证 |
|------|------|:--:|
| `/` | 首页 | 否 |
| `/products` | 商品列表 | 否 |
| `/product/:id` | 商品详情 | 否 |
| `/login` | 登录 | 否 |
| `/register` | 注册 | 否 |
| `/cart` | 购物车 | 是 |
| `/checkout` | 确认下单 | 是 |
| `/favorites` | 我的收藏 | 是 |
| `/orders` | 订单列表 | 是 |
| `/order/:id` | 订单详情 | 是 |
| `/address` | 地址管理 | 是 |
| `/coupons` | 优惠券 | 是 |
| `/profile` | 个人中心 | 是 |

## 主题色

| 变量 | 色值 | 用途 |
|------|------|------|
| `--primary` | `#ff4757` | 品牌主色 |
| `--green` | `#2ed573` | 成功/库存 |
| `--text` | `#2f3542` | 主文字 |
| `--bg` | `#f5f6fa` | 页面背景 |
