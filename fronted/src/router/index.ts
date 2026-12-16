import { createRouter, createWebHashHistory } from 'vue-router'
import AuthLayout from '@/layouts/AuthLayout.vue'
import LoginView from '@/views/auth/LoginView.vue'
import RegisterView from '@/views/auth/RegisterView.vue'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      component: AuthLayout,
      children: [
        { path: '', redirect: { name: 'login' } },
        { path: 'login', name: 'login', component: LoginView, meta: { title: '登录', guestOnly: true } },
        { path: 'register', name: 'register', component: RegisterView, meta: { title: '注册', guestOnly: true } },
      ],
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('@/views/home/HomeView.vue'),
      meta: { title: '首页', requiresAuth: true },
    },
    { path: '/:pathMatch(.*)*', redirect: { name: 'login' } },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

let sessionChecked = false
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (!sessionChecked || (to.meta.guestOnly && auth.user)) {
    await auth.restoreSession()
    sessionChecked = true
  }
  if (to.meta.requiresAuth && !auth.user) return { name: 'login' }
  if (to.meta.guestOnly && auth.user) return { name: 'home' }
})

router.afterEach((to) => {
  document.title = `${to.meta.title} · 人格星球`
})

export default router
