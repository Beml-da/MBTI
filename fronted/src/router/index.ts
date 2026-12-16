import { createRouter, createWebHashHistory } from 'vue-router'
import AuthLayout from '@/layouts/AuthLayout.vue'
import LoginView from '@/views/auth/LoginView.vue'
import RegisterView from '@/views/auth/RegisterView.vue'
import { useAuthStore } from '@/stores/auth'
import { useProfileStore } from '@/stores/profile'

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
    {
      path: '/onboarding',
      component: () => import('@/layouts/OnboardingLayout.vue'),
      meta: { requiresAuth: true, onboarding: true },
      children: [
        { path: '', name: 'onboarding', component: () => import('@/views/onboarding/WelcomeView.vue'), meta: { title: '建立人格档案' } },
        { path: '/assessment', name: 'assessment', component: () => import('@/views/onboarding/AssessmentView.vue'), meta: { title: '人格偏好问卷' } },
        { path: '/assessment/result/:id(\\d+)', name: 'result', component: () => import('@/views/onboarding/ResultView.vue'), meta: { title: '我的人格倾向' } },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: { name: 'login' } },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

let sessionChecked = false
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  const profiles = useProfileStore()
  if (!sessionChecked || (to.meta.guestOnly && auth.user)) {
    await auth.restoreSession()
    profiles.$reset()
    sessionChecked = true
  }
  if (!auth.user) profiles.$reset()
  if (to.meta.requiresAuth && !auth.user) return { name: 'login' }
  if (to.meta.guestOnly && auth.user) return { name: 'home' }
  if (!auth.user) return
  if (auth.user.role !== 'USER') return to.meta.onboarding ? { name: 'home' } : true

  if (!profiles.current && !profiles.failed) {
    try {
      await profiles.load()
    } catch {
      auth.user = null
      return { name: 'login' }
    }
  }
  if (profiles.failed) {
    if (to.name !== 'onboarding' && !(to.name === 'home' && profiles.visitHome)) return { name: 'onboarding' }
    return
  }
  if (to.name !== 'home') return
  const profile = profiles.current!
  if (profile.state === 'NEW') return { name: 'onboarding' }
  if (profile.state === 'DRAFT') return { name: 'assessment' }
  if (profile.state === 'PENDING') return { name: 'result', params: { id: profile.progressId } }
})

router.afterEach((to) => {
  document.title = `${to.meta.title} · 人格星球`
})

export default router
