<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import HomeLayout from './HomeLayout.vue'
import HomePanels from '@/views/home/HomePanels.vue'
import { useHome, type Panel } from '@/views/home/home'
import { useAuthStore } from '@/stores/auth'
import '@/styles/home.css'

const home = useHome()
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

function navigate(target: Panel) {
  if (target === 'profile' && home.account.role === 'USER') {
    router.push({ name: 'my-planet' })
  } else if (target === 'home' && route.name !== 'home') {
    router.push({ name: 'home' })
  } else {
    home.open(target)
  }
}

async function retry() {
  try {
    await home.planet.loadDetails()
  } catch {
    auth.user = null
    await router.replace({ name: 'login' })
  }
}
</script>

<template>
  <HomeLayout :nickname="home.nickname" :date-label="home.dateLabel" :avatar="home.planet.details?.info.avatar"
    :title="String(route.meta.title)" :on-planet="!!route.meta.personal || route.name === 'account-security'" @navigate="navigate">
    <p v-if="home.storageError" class="home-error" role="alert">本机存储不可用，心情记录和显示偏好可能无法保留。</p>
    <section v-if="route.meta.personal && home.planet.detailsFailed" class="home-card">
      <h2>暂时无法读取个人资料</h2>
      <p class="panel-note">请检查后端服务后重试，已保存的资料不会被覆盖。</p>
      <div><button class="outline-action" @click="retry">重新读取</button></div>
    </section>
    <RouterView v-else-if="!route.meta.personal || home.planet.details" v-slot="{ Component }">
      <component :is="Component" :home="home"/>
    </RouterView>
    <HomePanels :home="home"/>
  </HomeLayout>
</template>
