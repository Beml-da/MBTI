<script setup lang="ts">
import PlanetLayout from './PlanetLayout.vue'
import { useOnboarding } from '@/views/onboarding/useOnboarding'
import '@/styles/onboarding.css'

const { profiles, router, busy, run } = useOnboarding()

function retry() {
  run(async () => {
    await profiles.load()
    if (!profiles.failed) await router.replace({ name: 'home' })
  })
}

function visitHome() {
  profiles.visitHome = true
  router.replace({ name: 'home' })
}
</script>

<template>
  <PlanetLayout brand-link="/home">
    <main class="onboarding">
      <section v-if="profiles.failed" class="login-card journey-card compact-card">
        <p class="welcome-eyebrow">PERSONALITY PLANET</p>
        <h1>暂时没能读取你的档案</h1>
        <p>已有资料会保留。你可以稍后从「我的星球」重新加载。</p>
        <button class="login-button" :disabled="busy" @click="retry">{{ busy ? '正在读取…' : '重试' }}</button>
        <button class="journey-link" :disabled="busy" @click="visitHome">先去首页</button>
      </section>
      <RouterView v-else-if="profiles.current" v-slot="{ Component, route }">
        <component :is="Component" :key="route.path"/>
      </RouterView>
    </main>
  </PlanetLayout>
</template>
