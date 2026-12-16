<script setup lang="ts">
import { RouterLink, useRouter } from 'vue-router'
import RegisterForm from '@/components/auth/RegisterForm.vue'
import { useAuthStore } from '@/stores/auth'
import type { Policy } from '@/types/auth'

const emit = defineEmits<{ 'open-policy': [kind: Policy] }>()
const auth = useAuthStore()
const router = useRouter()

function onRegistered(username: string) {
  auth.registeredUsername = username
  void router.replace({ name: 'login' })
}
</script>

<template>
  <section class="login-card register-card" aria-labelledby="register-title">
    <span class="card-decoration" aria-hidden="true">✧</span>
    <div class="card-heading">
      <span class="welcome-eyebrow">YOUR STORY STARTS HERE</span>
      <h2 id="register-title" tabindex="-1">创建你的专属星球<span>。</span></h2>
      <p>只需一点点信息，故事从这里开始。</p>
    </div>
    <RegisterForm @open-policy="emit('open-policy', $event)" @registered="onRegistered" />
    <p class="register-prompt">已经有自己的星球？<RouterLink class="text-button" to="/login">返回登录 <span aria-hidden="true">↗</span></RouterLink></p>
    <div class="registration-signoff"><svg class="icon" aria-hidden="true"><use href="#icon-sparkle"/></svg><span>你的独特，值得被看见</span></div>
  </section>
</template>
