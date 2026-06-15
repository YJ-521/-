import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', component: () => import('../views/Home.vue') },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  { path: '/product/:id', component: () => import('../views/ProductDetail.vue') },
  { path: '/publish', component: () => import('../views/Publish.vue') },
  { path: '/my-products', component: () => import('../views/MyProducts.vue') },
  { path: '/my-orders', component: () => import('../views/MyOrders.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
