import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/', name: 'Home', component: () => import('@/views/Home.vue') },
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('@/views/Register.vue'), meta: { guest: true } },
  { path: '/generate', name: 'Generate', component: () => import('@/views/Generate.vue'), meta: { auth: true } },
  { path: '/templates', name: 'Templates', component: () => import('@/views/PromptTemplates.vue') },
  { path: '/templates/:id', name: 'TemplateDetail', component: () => import('@/views/TemplateDetail.vue') },
  { path: '/gallery/:id', name: 'GalleryDetail', component: () => import('@/views/GalleryDetail.vue') },
  { path: '/resources', name: 'Resources', component: () => import('@/views/Resources.vue'), meta: { auth: true } },
  { path: '/chat', name: 'Chat', component: () => import('@/views/Chat.vue'), meta: { auth: true } },
  { path: '/admin', name: 'Admin', component: () => import('@/views/Admin.vue'), meta: { auth: true, admin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (userStore.token && !userStore.userInfo) {
    await userStore.fetchUser()
  }

  if (to.meta.guest && userStore.isLoggedIn) {
    return next('/')
  }

  if (to.meta.auth && !userStore.isLoggedIn) {
    return next('/login')
  }

  if (to.meta.admin && !userStore.isAdmin) {
    return next('/')
  }

  next()
})

export default router
