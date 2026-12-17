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
      component: () => import('@/layouts/MemberLayout.vue'),
      meta: { requiresAuth: true, member: true },
      children: [
        { path: '', name: 'home', component: () => import('@/views/home/HomeView.vue'), meta: { title: '首页' } },
        { path: '/atlas', name: 'atlas', component: () => import('@/views/profile/CharacterAtlas.vue'), meta: { title: '人格图鉴' } },
        { path: '/profile', name: 'my-planet', component: () => import('@/views/profile/MyPlanet.vue'), meta: { title: '我的星球', personal: true } },
        { path: '/profile/edit', name: 'edit-profile', component: () => import('@/views/profile/EditProfile.vue'), meta: { title: '完善个人资料', personal: true } },
        { path: '/profile/security', name: 'account-security', component: () => import('@/views/profile/AccountSecurity.vue'), meta: { title: '账号安全' } },
      ],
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
  if (auth.user.role !== 'USER') return to.meta.onboarding || to.meta.personal ? { name: 'home' } : true

  if (to.name === 'account-security') {
    // 直接打开或刷新安全页时也显示账号头像。资料服务失败不影响改密。
    if (!profiles.details) {
      try {
        await profiles.loadDetails()
      } catch {
        auth.clearSession('登录已失效，请重新登录。')
        return { name: 'login' }
      }
    }
    return
  }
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
  if (!to.meta.member) return
  const profile = profiles.current!
  if (profile.state === 'NEW') return { name: 'onboarding' }
  if (profile.state === 'DRAFT') return { name: 'assessment' }
  if (profile.state === 'PENDING') return { name: 'result', params: { id: profile.progressId } }
  if (!profiles.details || profiles.detailsFailed) {
    try {
      await profiles.loadDetails()
    } catch {
      auth.user = null
      return { name: 'login' }
    }
  }
  if (to.name === 'edit-profile' && to.query.welcome && profiles.details?.info.revision) {
    return { name: 'home' }
  }
})

router.afterEach((to) => {
  document.title = `${to.meta.title} · 人格星球`
})

export default router
