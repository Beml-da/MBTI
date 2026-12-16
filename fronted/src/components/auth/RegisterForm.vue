<script setup lang="ts">
import { computed, nextTick, reactive, ref } from 'vue'
import { register } from '@/api/auth'
import { ApiError } from '@/api/http'

const emit = defineEmits<{
  registered: [username: string]
  'open-policy': [kind: 'terms' | 'privacy']
}>()

type Field = 'account' | 'email' | 'password' | 'confirmation' | 'agreement'

const form = reactive({ account: '', email: '', password: '', confirmation: '', agreement: false })
const touched = reactive<Record<Field, boolean>>({
  account: false,
  email: false,
  password: false,
  confirmation: false,
  agreement: false,
})
const formElement = ref<HTMLFormElement | null>(null)
const showPassword = ref(false)
const showConfirmation = ref(false)
const submitting = ref(false)
const feedback = ref('')
const fields: Field[] = ['account', 'email', 'password', 'confirmation', 'agreement']

const errors = computed<Record<Field, string>>(() => ({
  account: !form.account.trim()
    ? '先为自己取一个账号吧'
    : /^[A-Za-z0-9_]{4,20}$/.test(form.account.trim())
      ? ''
      : '账号需要 4–20 位，只能包含字母、数字或下划线',
  email: !form.email.trim()
    ? '请输入你的邮箱地址'
    : /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim()) && form.email.trim().length <= 254
      ? ''
      : '请检查邮箱格式，例如 hello@example.com',
  password: !form.password
    ? '为你的星球设置一个密码吧'
    : form.password.length < 8 || form.password.length > 32
      ? '密码需要 8–32 位字符'
      : /\s/.test(form.password)
        ? '密码中不能包含空格或其他空白字符'
        : !/[A-Za-z]/.test(form.password) || !/[0-9]/.test(form.password)
          ? '密码需要同时包含字母和数字'
          : new TextEncoder().encode(form.password).length > 72
            ? '密码的 UTF-8 长度不能超过 72 字节'
            : '',
  confirmation: !form.confirmation
    ? '请再输入一次密码'
    : form.confirmation !== form.password
      ? '两次输入的密码不一致，再检查一下吧'
      : '',
  agreement: form.agreement ? '' : '请先阅读并勾选用户协议和隐私政策',
}))

const passwordStrength = computed(() => {
  if (!form.password) return { level: 0, label: '尚未设置' }
  if (errors.value.password) return { level: 1, label: '待完善' }
  const moreVariety = /[^A-Za-z0-9]/.test(form.password)
    || (/[a-z]/.test(form.password) && /[A-Z]/.test(form.password))
  return form.password.length >= 12 && moreVariety
    ? { level: 3, label: '较强' }
    : { level: 2, label: '适中' }
})

function hasError(field: Field) {
  return touched[field] && Boolean(errors.value[field])
}

function onInput() {
  feedback.value = ''
}

function onBlur(field: Field) {
  if (field === 'account' || field === 'email') form[field] = form[field].trim()
  touched[field] = true
}

async function submitRegistration() {
  if (submitting.value) return
  feedback.value = ''
  form.account = form.account.trim()
  form.email = form.email.trim()
  fields.forEach((field) => { touched[field] = true })

  const firstError = fields.find((field) => errors.value[field])
  if (firstError) {
    await nextTick()
    formElement.value?.querySelector<HTMLInputElement>(`[name="${firstError}"]`)?.focus()
    return
  }

  submitting.value = true
  try {
    const user = await register({
      username: form.account,
      email: form.email,
      password: form.password,
      agreement: form.agreement,
    })
    touched.password = touched.confirmation = false
    form.password = form.confirmation = ''
    emit('registered', user.username)
  } catch (error) {
    feedback.value = error instanceof ApiError ? error.message : '注册服务暂时不可用，请稍后再试。'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <form ref="formElement" class="login-form register-form" novalidate @submit.prevent="submitRegistration">
    <div class="form-field">
      <label for="register-account">账号</label>
      <div class="input-wrap" :class="{ 'has-error': hasError('account') }">
        <svg class="icon input-icon" aria-hidden="true"><use href="#icon-user"/></svg>
        <input
          id="register-account"
          v-model="form.account"
          name="account"
          type="text"
          autocomplete="username"
          autocapitalize="none"
          :spellcheck="false"
          placeholder="4–20 位字母、数字或下划线"
          required
          :aria-invalid="hasError('account')"
          :aria-describedby="hasError('account') ? 'register-account-error' : undefined"
          @input="onInput"
          @blur="onBlur('account')"
        >
      </div>
      <p v-if="hasError('account')" id="register-account-error" class="field-error">{{ errors.account }}</p>
    </div>

    <div class="form-field">
      <label for="register-email">邮箱</label>
      <div class="input-wrap" :class="{ 'has-error': hasError('email') }">
        <svg class="icon input-icon" aria-hidden="true"><use href="#icon-mail"/></svg>
        <input
          id="register-email"
          v-model="form.email"
          name="email"
          type="email"
          autocomplete="email"
          autocapitalize="none"
          :spellcheck="false"
          placeholder="你的常用邮箱"
          required
          :aria-invalid="hasError('email')"
          :aria-describedby="hasError('email') ? 'register-email-error' : undefined"
          @input="onInput"
          @blur="onBlur('email')"
        >
      </div>
      <p v-if="hasError('email')" id="register-email-error" class="field-error">{{ errors.email }}</p>
    </div>

    <div class="form-field">
      <label for="register-password">密码</label>
      <div class="input-wrap" :class="{ 'has-error': hasError('password') }">
        <svg class="icon input-icon" aria-hidden="true"><use href="#icon-lock"/></svg>
        <input
          id="register-password"
          v-model="form.password"
          name="password"
          :type="showPassword ? 'text' : 'password'"
          autocomplete="new-password"
          placeholder="设置一个安心的密码"
          required
          :aria-invalid="hasError('password')"
          :aria-describedby="`register-password-hint register-password-strength${hasError('password') ? ' register-password-error' : ''}`"
          @input="onInput"
          @blur="onBlur('password')"
        >
        <button
          class="password-toggle"
          type="button"
          :aria-label="showPassword ? '隐藏密码' : '显示密码'"
          :aria-pressed="showPassword"
          aria-controls="register-password"
          @click="showPassword = !showPassword"
        >
          <svg class="icon" aria-hidden="true"><use :href="showPassword ? '#icon-eye-off' : '#icon-eye'"/></svg>
        </button>
      </div>
      <p id="register-password-hint" class="password-hint">8–32 位，包含字母和数字，不含空格</p>
      <div class="password-strength" :data-level="passwordStrength.level">
        <div class="strength-track" aria-hidden="true">
          <span v-for="level in 3" :key="level" :class="{ filled: level <= passwordStrength.level }"></span>
        </div>
        <span id="register-password-strength" class="strength-label">密码强度：{{ passwordStrength.label }}</span>
      </div>
      <p v-if="hasError('password')" id="register-password-error" class="field-error">{{ errors.password }}</p>
    </div>

    <div class="form-field">
      <label for="register-confirmation">确认密码</label>
      <div class="input-wrap" :class="{ 'has-error': hasError('confirmation') }">
        <svg class="icon input-icon" aria-hidden="true"><use href="#icon-lock"/></svg>
        <input
          id="register-confirmation"
          v-model="form.confirmation"
          name="confirmation"
          :type="showConfirmation ? 'text' : 'password'"
          autocomplete="new-password"
          placeholder="再输入一次密码"
          required
          :aria-invalid="hasError('confirmation')"
          :aria-describedby="hasError('confirmation') ? 'register-confirmation-error' : undefined"
          @input="onInput"
          @blur="onBlur('confirmation')"
        >
        <button
          class="password-toggle"
          type="button"
          :aria-label="showConfirmation ? '隐藏确认密码' : '显示确认密码'"
          :aria-pressed="showConfirmation"
          aria-controls="register-confirmation"
          @click="showConfirmation = !showConfirmation"
        >
          <svg class="icon" aria-hidden="true"><use :href="showConfirmation ? '#icon-eye-off' : '#icon-eye'"/></svg>
        </button>
      </div>
      <p v-if="hasError('confirmation')" id="register-confirmation-error" class="field-error">{{ errors.confirmation }}</p>
    </div>

    <div class="agreement-field">
      <div class="agreement-option">
        <input
          id="register-agreement"
          v-model="form.agreement"
          name="agreement"
          type="checkbox"
          required
          :aria-invalid="hasError('agreement')"
          :aria-describedby="hasError('agreement') ? 'register-agreement-error' : undefined"
          @change="onInput"
          @blur="onBlur('agreement')"
        >
        <div class="agreement-copy">
          <label for="register-agreement">我已阅读并同意</label>
          <button class="text-button" type="button" @click="emit('open-policy', 'terms')">《用户协议》</button>
          <span>和</span>
          <button class="text-button" type="button" @click="emit('open-policy', 'privacy')">《隐私政策》</button>
        </div>
      </div>
      <p v-if="hasError('agreement')" id="register-agreement-error" class="field-error">{{ errors.agreement }}</p>
    </div>

    <button class="login-button register-button" type="submit" :disabled="submitting">
      <span>{{ submitting ? '创建中…' : '创建我的星球' }}</span>
      <svg class="icon" aria-hidden="true"><use :href="submitting ? '#icon-sparkle' : '#icon-arrow'"/></svg>
    </button>

    <div class="registration-status" role="status" aria-live="polite" aria-atomic="true">
      <p v-if="feedback" class="field-error">{{ feedback }}</p>
    </div>
    <p class="preview-note">注册成功后，可使用账号或邮箱登录。</p>
  </form>
</template>

<style scoped>
.register-form .form-field + .form-field { margin-top: 15px; }
.password-hint { margin: 7px 0 0; color: var(--color-muted); font-size: 10px; line-height: 1.6; }
.password-strength { display: flex; align-items: center; gap: 10px; margin-top: 7px; }
.strength-track { display: flex; gap: 4px; flex: 1; }
.strength-track span { height: 3px; flex: 1; border-radius: 3px; background: var(--color-border); transition: background-color .2s; }
.strength-track .filled { background: var(--color-peach); }
.password-strength[data-level='2'] .filled { background: var(--color-purple); }
.password-strength[data-level='3'] .filled { background: var(--color-mint); }
.strength-label { flex-shrink: 0; font-size: 9px; color: var(--color-muted); line-height: 1.5; }
.agreement-field { margin: 18px 0; }
.agreement-option { display: flex; align-items: flex-start; gap: 8px; }
.agreement-option > input { flex-shrink: 0; width: 14px; height: 14px; margin: 4px 0 0; accent-color: var(--color-primary); cursor: pointer; }
.agreement-option > input:focus-visible { outline: 3px solid var(--color-focus-ring); outline-offset: 3px; }
.agreement-copy { color: var(--color-body); font-size: 11px; line-height: 1.9; }
.agreement-copy > label { cursor: pointer; }
.agreement-copy .text-button { font-size: inherit; line-height: inherit; padding: 0; }
.agreement-copy .text-button:hover { text-decoration: underline; text-underline-offset: 3px; }
.register-button:disabled { cursor: default; opacity: .76; transform: none; filter: none; box-shadow: none; }
.register-button:disabled .icon { transform: none; }
.preview-note { margin: 12px 0 0; color: var(--color-muted); font-size: 10px; line-height: 1.7; text-align: center; }

@media (min-width: 801px) and (max-height: 760px) {
  .register-form .form-field + .form-field { margin-top: 11px; }
  .agreement-field { margin-block: 13px; }
  .password-hint, .password-strength { margin-top: 5px; }
}

@media (max-width: 380px) {
  .agreement-option { gap: 7px; }
  .agreement-copy { font-size: 10px; }
  .strength-label { font-size: 8px; }
}

@media (prefers-reduced-motion: reduce) {
  .strength-track span { transition: none; }
}
</style>
