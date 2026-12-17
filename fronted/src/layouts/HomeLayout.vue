<script setup lang="ts">
import { onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import HomeIcon from '@/components/home/HomeIcon.vue'
import AccountAvatar from '@/components/home/AccountAvatar.vue'
import type { Avatar } from '@/api/personalInfo'
import SidebarArt from '@/components/home/SidebarArt.vue'
import { useTheme } from '@/composables/useTheme'
import { useAuthStore } from '@/stores/auth'
import { navigation, type Panel } from '@/views/home/home'

defineProps<{ nickname: string; dateLabel: string; title: string; onPlanet: boolean; avatar?: Avatar }>()
const emit = defineEmits<{ navigate: [target: Panel] }>()
const { isDark, toggleTheme } = useTheme()
const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const menu = ref(false)
const account = ref<HTMLDetailsElement>()
const busy = ref(false)
const error = ref('')

function closeMenus() {
  menu.value = false
  if (account.value) account.value.open = false
}

function navigate(target: Panel) {
  closeMenus()
  if (target === 'home') window.scrollTo({ top: 0 })
  emit('navigate', target)
}
function outside(event: Event) {
  if (account.value && !account.value.contains(event.target as Node)) account.value.open = false
}
function leaveAccountMenu(event: FocusEvent) {
  if (event.relatedTarget instanceof Node && account.value && !account.value.contains(event.relatedTarget)) {
    account.value.open = false
  }
}
document.addEventListener('pointerdown', outside)
onUnmounted(() => document.removeEventListener('pointerdown', outside))
async function signOut() {
  if (busy.value) return
  busy.value = true
  error.value = ''
  closeMenus()
  try {
    await auth.signOut()
    await router.replace({ name: 'login' })
  } catch {
    error.value = '退出登录失败，请稍后再试。'
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="home-page" @keydown.esc="closeMenus">
    <button v-if="menu" class="rail-mask" type="button" aria-label="关闭导航" @click="closeMenus"></button>
    <aside id="home-nav" class="home-rail" :class="{ expanded: menu }">
      <div class="rail-heading">
        <a class="brand" href="#/home" aria-label="人格星球首页" @click.prevent="navigate('home')">
          <span class="brand-mark"><HomeIcon name="planet"/></span>
          <span class="brand-copy"><strong>人格星球</strong><span>PERSONALITY PLANET</span></span>
        </a>
        <button class="compact-only" aria-label="收起导航" @click="closeMenus"><HomeIcon name="close"/></button>
      </div>
      <nav aria-label="主导航" class="rail-items">
        <button v-for="[target, label] in navigation" :key="target" :aria-current="target === 'home' && route.name === 'home' ? 'page' : undefined"
          :title="label" @click="navigate(target)">
          <HomeIcon :name="target"/><span>{{ label }}</span><HomeIcon v-if="target==='home' && route.name === 'home'" name="sparkle"/>
        </button>
      </nav>
      <div class="rail-spacer"></div>
      <div class="rail-items rail-account">
        <button title="我的星球" :aria-current="onPlanet ? 'page' : undefined" @click="navigate('profile')"><HomeIcon name="planet"/><span>我的星球</span><HomeIcon v-if="onPlanet" name="sparkle"/></button>
        <button title="隐私与设置" @click="navigate('settings')"><HomeIcon name="settings"/><span>隐私与设置</span></button>
      </div>
      <div class="rail-scene">
        <SidebarArt/>
        <p>每一种性格，都有自己的光。</p>
      </div>
    </aside>
    <div class="home-stage">
      <header class="home-bar">
        <div class="bar-title">
          <button class="compact-only" aria-label="展开导航" aria-controls="home-nav" :aria-expanded="menu" @click="menu = true"><HomeIcon name="menu"/></button>
          <strong>{{ title }}</strong><span class="home-date"><HomeIcon name="calendar"/>{{ dateLabel }}</span>
        </div>
        <div class="bar-user">
          <button class="theme-toggle" type="button" role="switch" :aria-checked="isDark" aria-label="夜间模式" :title="isDark ? '切换到日间模式' : '切换到夜间模式'" @click="toggleTheme">
            <HomeIcon :name="isDark ? 'moon' : 'sun'"/><span>夜间模式</span>
            <span class="theme-switch-track"><span class="theme-switch-thumb"></span></span>
          </button>
          <details ref="account" class="user-menu" @focusout="leaveAccountMenu">
            <summary aria-label="账号菜单"><AccountAvatar :avatar="avatar"/><span>{{ nickname }}</span><HomeIcon name="down"/></summary>
            <div class="user-pop">
              <button @click="navigate('profile')"><HomeIcon name="planet"/>我的星球</button>
              <button @click="navigate('settings')"><HomeIcon name="settings"/>隐私与设置</button>
              <button :disabled="busy" @click="signOut"><HomeIcon name="logout"/>退出登录</button>
            </div>
          </details>
        </div>
      </header>
      <p v-if="error" class="home-error" role="alert">{{ error }}</p>
      <main><slot /></main>
    </div>
  </div>
</template>
