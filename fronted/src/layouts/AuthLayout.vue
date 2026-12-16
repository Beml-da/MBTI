<script setup lang="ts">
import { computed, nextTick, onUnmounted, ref, watch } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import PlanetLayout from './PlanetLayout.vue'
import WelcomePanel from '@/components/planet/WelcomePanel.vue'
import type { Policy } from '@/types/auth'

const route = useRoute()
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
    description: '注册时，本地数据库会保存账号、邮箱和密码哈希。登录状态通过会话 Cookie 保持。勾选“记住账号”只会在本机记住账号和邮箱。登录后，建档选择、问卷答案和结果按账号保存，仅本人可在应用内查看。',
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
  <PlanetLayout>
    <main class="login-layout" :class="{ 'register-layout': isRegister }">
      <WelcomePanel :is-register="isRegister" />
      <RouterView v-slot="{ Component }">
        <component :is="Component" @open-policy="openModal" />
      </RouterView>
    </main>

    <template #dialog>
    <dialog ref="modalElement" class="info-dialog" aria-labelledby="modal-title" aria-describedby="modal-description" @close="onModalClose" @click="(event) => { if (event.target === modalElement) closeModal() }">
      <div class="dialog-content"><button class="dialog-close" type="button" aria-label="关闭弹窗" @click="closeModal"><svg class="icon" aria-hidden="true"><use href="#icon-close"/></svg></button><span class="dialog-planet"><svg class="icon"><use href="#icon-planet"/></svg></span><p class="welcome-eyebrow">{{ modalContent.eyebrow }}</p><h2 id="modal-title">{{ modalContent.title }}</h2><p id="modal-description">{{ modalContent.description }}</p><button class="login-button" type="button" @click="closeModal">{{ isRegister ? '继续创建我的星球' : '回到我的星球' }}</button></div>
    </dialog>
    </template>
  </PlanetLayout>
</template>
