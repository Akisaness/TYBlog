import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: () => import('@/views/home/home.vue') },
    { path: '/article/:id', component: () => import('@/views/article/article.vue') },
    { path: '/login', component: () => import('@/views/login/login.vue') },
    { path: '/category', component: () => import('@/views//category/category.vue') },
    { path: '/tag', component: () => import('@/views//tag/tag.vue') },
    { path: '/about', component: () => import('@/views/home/home.vue') }
  ]
})

export default router