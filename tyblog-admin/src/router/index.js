import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/login.vue')
    },
    {
      path: '/',
      component: () => import('@/views/layout/layout.vue'),
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', component: () => import('@/views/dashboard/dashboard.vue') },
        { path: 'article', component: () => import('@/views/article/article.vue') },
        { path: 'category', component: () => import('@/views/category/category.vue') },
        { path: 'tag', component: () => import('@/views/tag/index.vue') },
        { path: 'comment', component: () => import('@/views/comment/comment.vue') }
      ]
    }
  ]
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path !== '/login' && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router