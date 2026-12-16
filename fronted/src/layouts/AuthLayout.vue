<script setup lang="ts">
import { computed, nextTick, onUnmounted, ref, watch } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { useTheme } from '@/composables/useTheme'
import WelcomePanel from '@/components/planet/WelcomePanel.vue'
import type { Policy } from '@/types/auth'

const route = useRoute()
const { isDark, toggleTheme } = useTheme()
const isRegister = computed(() => route.name === 'register')
const modalElement = ref<HTMLDialogElement | null>(null)
const modalKind = ref<Policy>('terms')
let previousFocus: HTMLElement | null = null

const modalContent = computed(() => ({
  forgot: {
    eyebrow: 'FIND YOUR WAY BACK',
    title: '我们会帮你找回连接',
    description: '本地测试阶段暂未开放密码找回功能，请使用测试账号。',
  },
  terms: {
    eyebrow: 'BEFORE WE BEGIN',
    title: '用户协议',
    description: '当前为本地测试环境，请使用测试资料注册，避免填写真实个人信息。正式用户协议将在上线前提供。',
  },
  privacy: {
    eyebrow: 'YOUR OWN LITTLE WORLD',
    title: '隐私政策',
    description: '注册时，本地数据库会保存账号、邮箱和密码哈希。登录状态通过会话 Cookie 保持。勾选“记住账号”后，本页面只在本机记住账号和邮箱，不保存密码。',
  },
}[modalKind.value]))

watch(() => route.name, async () => {
  closeModal()
  await nextTick()
  document.querySelector<HTMLElement>('.card-heading h2')?.focus({ preventScroll: true })
})

onUnmounted(() => {
  document.body.style.overflow = ''
})

async function openModal(kind: Policy) {
  modalKind.value = kind
  previousFocus = document.activeElement instanceof HTMLElement ? document.activeElement : null
  await nextTick()
  modalElement.value?.showModal()
  document.body.style.overflow = 'hidden'
}

function closeModal() {
  modalElement.value?.close()
}

function onModalClose() {
  document.body.style.overflow = ''
  if (previousFocus?.isConnected) previousFocus.focus()
}
</script>

<template>
  <div class="login-page">
    <header class="site-header">
      <RouterLink class="brand" to="/login" aria-label="人格星球首页">
        <span class="brand-mark"><svg class="icon"><use href="#icon-planet"/></svg></span>
        <span class="brand-copy"><strong>人格星球</strong><span>PERSONALITY PLANET</span></span>
      </RouterLink>
      <div class="header-actions">
        <p class="header-note"><span class="tiny-star">✦</span> 让每一种你，都被温柔以待</p>
        <button class="theme-toggle" type="button" role="switch" :aria-checked="isDark" aria-label="夜间模式" :title="isDark ? '切换到日间模式' : '切换到夜间模式'" @click="toggleTheme">
          <svg class="icon" aria-hidden="true"><use :href="isDark ? '#icon-moon' : '#icon-sun'"/></svg>
          <span>夜间模式</span>
          <span class="theme-switch-track" aria-hidden="true"><span class="theme-switch-thumb"></span></span>
        </button>
      </div>
    </header>

    <main class="login-layout" :class="{ 'register-layout': isRegister }">
      <WelcomePanel :is-register="isRegister" />
      <RouterView v-slot="{ Component }">
        <component :is="Component" @open-policy="openModal" />
      </RouterView>
    </main>

    <footer class="site-footer"><span>© {{ new Date().getFullYear() }} 人格星球</span><span class="footer-message"><span aria-hidden="true">✦</span> 每一种性格，都有自己的光。</span><span class="footer-ending">探索人格 · 连接彼此</span></footer>

    <dialog ref="modalElement" class="info-dialog" aria-labelledby="modal-title" aria-describedby="modal-description" @close="onModalClose" @click="(event) => { if (event.target === modalElement) closeModal() }">
      <div class="dialog-content"><button class="dialog-close" type="button" aria-label="关闭弹窗" @click="closeModal"><svg class="icon" aria-hidden="true"><use href="#icon-close"/></svg></button><span class="dialog-planet"><svg class="icon"><use href="#icon-planet"/></svg></span><p class="welcome-eyebrow">{{ modalContent.eyebrow }}</p><h2 id="modal-title">{{ modalContent.title }}</h2><p id="modal-description">{{ modalContent.description }}</p><button class="login-button" type="button" @click="closeModal">{{ isRegister ? '继续创建我的星球' : '回到我的星球' }}</button></div>
    </dialog>
  </div>
</template>
