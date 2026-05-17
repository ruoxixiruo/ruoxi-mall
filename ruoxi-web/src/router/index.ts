import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/',             name: 'home',            component: () => import('@/views/Home.vue') },
    { path: '/products',     name: 'products',        component: () => import('@/views/ProductList.vue') },
    { path: '/product/:id',  name: 'product-detail',  component: () => import('@/views/ProductDetail.vue') },
    { path: '/login',        name: 'login',           component: () => import('@/views/Login.vue'),    meta: { guest: true } },
    { path: '/register',     name: 'register',        component: () => import('@/views/Register.vue'), meta: { guest: true } },
    { path: '/cart',         name: 'cart',            component: () => import('@/views/Cart.vue'),     meta: { auth: true } },
    { path: '/checkout',     name: 'checkout',        component: () => import('@/views/Checkout.vue'), meta: { auth: true } },
    { path: '/favorites',    name: 'favorites',      component: () => import('@/views/Favorites.vue'), meta: { auth: true } },
    { path: '/orders',       name: 'orders',          component: () => import('@/views/Orders.vue'),   meta: { auth: true } },
    { path: '/order/:id',    name: 'order-detail',    component: () => import('@/views/OrderDetail.vue'), meta: { auth: true } },
    { path: '/address',      name: 'address',         component: () => import('@/views/Address.vue'),  meta: { auth: true } },
    { path: '/coupons',      name: 'coupons',         component: () => import('@/views/Coupons.vue'),  meta: { auth: true } },
    { path: '/profile',      name: 'profile',         component: () => import('@/views/Profile.vue'),  meta: { auth: true } },
    { path: '/admin', redirect: '/admin/products' },
    { path: '/admin',        component: () => import('@/views/admin/AdminLayout.vue'), meta: { auth: true },
      children: [
        { path: 'products',  name: 'admin-products',  component: () => import('@/views/admin/AdminProducts.vue') },
        { path: 'categories', name: 'admin-categories', component: () => import('@/views/admin/AdminCategories.vue') },
        { path: 'users',     name: 'admin-users',    component: () => import('@/views/admin/AdminUsers.vue') },
        { path: 'coupons',   name: 'admin-coupons',  component: () => import('@/views/admin/AdminCoupons.vue') },
      ]
    },
  ]
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.auth && !token) return next('/login?redirect=' + to.path)
  if (to.meta.guest && token) return next('/')
  next()
})

export default router
