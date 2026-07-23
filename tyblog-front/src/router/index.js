import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: () => import('@/views/home/index.vue') },
    { path: '/article/:id', component: () => import('@/views/article/index.vue') },
    { path: '/login', component: () => import('@/views/login/index.vue') },
    { path: '/category', component: () => import('@/views/home/index.vue') },
    { path: '/tag', component: () => import('@/views/home/index.vue') },
    { path: '/about', component: () => import('@/views/home/index.vue') }
  ]
})

export default router