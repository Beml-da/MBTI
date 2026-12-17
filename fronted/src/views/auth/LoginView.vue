<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { ApiError } from '@/api/http'
import LoginCard from '@/components/auth/LoginCard.vue'
import { useAuthStore } from '@/stores/auth'
import type { Policy } from '@/types/auth'

const emit = defineEmits<{ 'open-policy': [kind: Policy] }>()
const auth = useAuthStore()
const router = useRouter()
const registered = ref(false)
const notice = ref('')
const loginMode = ref<'account' | 'email'>('account')
const account = ref('')
const email = ref('')
const password = ref('')
const showPassword = ref(false)
const rememberAccount = ref(false)
const submitting = ref(false)
const errors = ref<{ identifier?: string; password?: string }>({})
const feedback = ref('')
const accountInput = ref<HTMLInputElement | null>(null)
const passwordInput = ref<HTMLInputElement | null>(null)

onMounted(() => {
  const previous = auth.loginNotice
  auth.loginNotice = null
  if (auth.registeredUsername) {
    account.value = auth.registeredUsername
    auth.registeredUsername = ''
    registered.value = true
    return
  }
  try {
    const saved = localStorage.getItem('personality-planet-remembered-account')
    if (saved) {
      const data: unknown = JSON.parse(saved)
      if (data && typeof data === 'object' && 'account' in data && typeof data.account === 'string') {
        account.value = data.account
        if ('email' in data && typeof data.email === 'string') email.value = data.email
        rememberAccount.value = true
      }
    }
  } catch {
    // The form remains usable when browser storage is unavailable.
  }
  if (previous) {
    if (account.value !== previous.username) {
      rememberAccount.value = false
      email.value = ''
    }
    account.value = previous.username
    notice.value = previous.message
  }
})

function changeMode(mode: 'account' | 'email') {
  if (submitting.value) return
  loginMode.value = mode
  clearFeedback()
}

function clearFeedback() {
  notice.value = ''
  registered.value = false
  errors.value = {}
  feedback.value = ''
}

async function submitLogin() {
  if (submitting.value) return
  const identifier = (loginMode.value === 'account' ? account.value : email.value).trim()
  clearFeedback()

  if (!identifier) {
    errors.value.identifier = loginMode.value === 'account' ? '先告诉我们你的账号吧' : '请输入你的邮箱地址'
  } else if (loginMode.value === 'email' && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(identifier)) {
    errors.value.identifier = '请检查一下邮箱格式，例如 hello@example.com'
  }
  if (!password.value) errors.value.password = '还需要输入密码哦'

  if (errors.value.identifier || errors.value.password) {
    await nextTick()
    if (errors.value.identifier) accountInput.value?.focus()
    else passwordInput.value?.focus()
    return
  }

  submitting.value = true
  try {
    await auth.signIn(identifier, password.value)
    password.value = ''
    showPassword.value = false
  } catch (error) {
    feedback.value = error instanceof ApiError ? error.message : '登录服务暂时不可用，请稍后再试。'
    return
  } finally {
    submitting.value = false
  }

  try {
    if (rememberAccount.value) {
      localStorage.setItem('personality-planet-remembered-account', JSON.stringify({
        account: account.value.trim(),
        email: email.value.trim(),
      }))
    } else {
      localStorage.removeItem('personality-planet-remembered-account')
    }
  } catch {
    // Remembering an account is optional; passwords are never stored.
  }
  await router.replace({ name: 'home' })
}
</script>

<template>
  <LoginCard>
    <div class="login-tabs" aria-label="登录方式">
      <button type="button" :class="{ active: loginMode === 'account' }" :aria-pressed="loginMode === 'account'" @click="changeMode('account')">账号登录</button>
      <button type="button" :class="{ active: loginMode === 'email' }" :aria-pressed="loginMode === 'email'" @click="changeMode('email')">邮箱登录</button>
    </div>

    <form class="login-form" novalidate @submit.prevent="submitLogin">
      <div class="form-field">
        <label for="identifier">{{ loginMode === 'account' ? '账号' : '邮箱' }}</label>
        <div class="input-wrap" :class="{ 'has-error': errors.identifier }">
          <svg class="icon input-icon" aria-hidden="true"><use :href="loginMode === 'account' ? '#icon-user' : '#icon-mail'"/></svg>
          <input v-if="loginMode === 'account'" id="identifier" ref="accountInput" v-model="account" name="username" type="text" autocomplete="username" placeholder="请输入你的用户名" maxlength="64" :aria-invalid="Boolean(errors.identifier)" :aria-describedby="errors.identifier ? 'identifier-error' : undefined" @input="clearFeedback">
          <input v-else id="identifier" ref="accountInput" v-model="email" name="email" type="email" autocomplete="username" placeholder="请输入你的邮箱地址" maxlength="254" :aria-invalid="Boolean(errors.identifier)" :aria-describedby="errors.identifier ? 'identifier-error' : undefined" @input="clearFeedback">
        </div>
        <p v-if="errors.identifier" id="identifier-error" class="field-error" role="alert">{{ errors.identifier }}</p>
      </div>

      <div class="form-field">
        <label for="password">密码</label>
        <div class="input-wrap" :class="{ 'has-error': errors.password }">
          <svg class="icon input-icon" aria-hidden="true"><use href="#icon-lock"/></svg>
          <input id="password" ref="passwordInput" v-model="password" name="password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" placeholder="请输入你的密码" maxlength="128" :aria-invalid="Boolean(errors.password)" :aria-describedby="errors.password ? 'password-error' : undefined" @input="clearFeedback">
          <button class="password-toggle" type="button" :aria-label="showPassword ? '隐藏密码' : '显示密码'" :aria-pressed="showPassword" @click="showPassword = !showPassword"><svg class="icon" aria-hidden="true"><use :href="showPassword ? '#icon-eye-off' : '#icon-eye'"/></svg></button>
        </div>
        <p v-if="errors.password" id="password-error" class="field-error" role="alert">{{ errors.password }}</p>
      </div>

      <div class="form-options"><label class="remember-option"><input v-model="rememberAccount" type="checkbox" name="remember"><span>记住账号</span></label><button class="text-button" type="button" @click="emit('open-policy', 'forgot')">忘记密码？</button></div>
      <button class="login-button" type="submit" :disabled="submitting"><span>{{ submitting ? '登录中…' : '登录，回到我的星球' }}</span><svg class="icon" aria-hidden="true"><use href="#icon-arrow"/></svg></button>
      <div v-if="registered || notice" class="form-feedback" role="status">
        <svg class="icon" aria-hidden="true"><use href="#icon-sparkle"/></svg>
        <p>{{ notice || '注册成功，输入密码就可以登录了。' }}</p>
      </div>
      <p v-if="feedback" class="field-error" role="alert">{{ feedback }}</p>
    </form>

    <p class="register-prompt">还没有自己的星球？<RouterLink class="text-button" to="/register">立即注册 <span aria-hidden="true">↗</span></RouterLink></p>
    <div class="gentle-divider"><span></span><svg class="icon" aria-hidden="true"><use href="#icon-sparkle"/></svg><span></span></div>
    <p class="terms-note">登录前，请阅读并了解<br><button type="button" @click="emit('open-policy', 'terms')">用户协议</button><span>与</span><button type="button" @click="emit('open-policy', 'privacy')">隐私政策</button></p>
  </LoginCard>
</template>
