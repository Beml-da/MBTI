<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import { onBeforeRouteLeave, useRouter } from 'vue-router'
import { changePassword, getSessions, logoutOthers } from '@/api/auth'
import { ApiError } from '@/api/http'
import { useAuthStore } from '@/stores/auth'
import { passwordError } from '@/components/auth/password'
import AccountAvatar from '@/components/home/AccountAvatar.vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import OrbitSky from '@/components/home/OrbitSky.vue'
import type { HomeState } from '@/views/home/home'

const props = defineProps<{ home: HomeState }>()
const router = useRouter()
const auth = useAuthStore()
const fields = [
  { key: 'currentPassword', label: '当前密码', placeholder: '请输入当前登录密码' },
  { key: 'newPassword', label: '新密码', placeholder: '请输入新密码' },
  { key: 'confirmation', label: '确认新密码', placeholder: '请再次输入新密码' },
] as const
type Field = typeof fields[number]['key']
const form = reactive({ currentPassword: '', newPassword: '', confirmation: '' })
const visible = reactive({ currentPassword: false, newPassword: false, confirmation: false })
const touched = reactive({ currentPassword: false, newPassword: false, confirmation: false })
const saving = ref(false)
const sessionBusy = ref(false)
const otherCount = ref<number | null>(null)
const confirmExit = ref(false)
const sessionNotice = ref('')
const sessionError = ref('')
const serviceMissing = ref(false)
const currentError = ref('')
const saveError = ref('')
const showEmail = ref(false)
const account = props.home.account
const emailLabel = computed(() => {
  const [name, domain] = account.email.split('@')
  return showEmail.value ? account.email : name?.slice(0, 1) + '***@' + domain
})

const errors = computed<Record<Field, string>>(() => ({
  currentPassword: currentError.value || (!form.currentPassword ? '请输入当前密码'
    : new TextEncoder().encode(form.currentPassword).length > 72 ? '请检查当前密码长度' : ''),
  newPassword: !form.newPassword ? '请输入新密码'
    : form.newPassword === form.currentPassword ? '新密码不能与当前密码相同' : passwordError(form.newPassword),
  confirmation: !form.confirmation ? '请再次输入新密码'
    : form.confirmation !== form.newPassword ? '两次输入的新密码不一致' : '',
}))
function edited(field: Field) {
  if (field === 'currentPassword') currentError.value = ''
  saveError.value = ''
}

function clearFields() {
  for (const { key } of fields) {
    form[key] = ''
    visible[key] = false
    touched[key] = false
  }
}

let disposed = false
onUnmounted(() => {
  disposed = true
  clearFields()
})
onBeforeRouteLeave(() => {
  if (saving.value && auth.user) return false
})

async function backToLogin(message: string) {
  clearFields()
  auth.clearSession(message)
  await router.replace({ name: 'login' })
}

async function expired(error: unknown) {
  if (!(error instanceof ApiError) || error.status !== 401) return false
  if (!disposed) await backToLogin('登录已失效，请重新登录。')
  return true
}

async function save() {
  if (saving.value || sessionBusy.value || serviceMissing.value) return
  fields.forEach(({ key }) => { touched[key] = true })
  const first = fields.find(({ key }) => errors.value[key])
  if (first) {
    await nextTick()
    document.getElementById(first.key)?.focus()
    return
  }
  saving.value = true
  saveError.value = ''
  try {
    await changePassword({ ...form })
    if (!disposed) await backToLogin('密码已修改，所有登录已退出。请使用新密码登录。')
  } catch (e) {
    if (await expired(e)) return
    if (e instanceof ApiError && e.code === 'CURRENT_PASSWORD_INVALID') {
      form.currentPassword = ''
      visible.currentPassword = false
      currentError.value = e.message
      await nextTick()
      document.getElementById('currentPassword')?.focus()
    } else if (e instanceof ApiError && e.status === 404) {
      serviceMissing.value = true
    } else {
      saveError.value = e instanceof ApiError ? e.message : '暂时无法确认修改结果，请检查网络后重新登录。'
    }
  } finally {
    saving.value = false
  }
}

async function sessions(revoke = false) {
  if (sessionBusy.value || saving.value) return
  sessionBusy.value = true
  sessionError.value = ''
  sessionNotice.value = ''
  confirmExit.value = false
  try {
    if (revoke) {
      const { ended } = await logoutOthers()
      sessionNotice.value = ended ? '已退出其他登录，当前登录已保留。' : '没有其他登录需要退出。'
      otherCount.value = 0
    } else {
      otherCount.value = (await getSessions()).others
    }
    serviceMissing.value = false
  } catch (e) {
    if (await expired(e)) return
    serviceMissing.value = e instanceof ApiError && e.status === 404
    if (!serviceMissing.value) {
      sessionError.value = e instanceof ApiError ? e.message : '暂时无法管理登录，请检查后端服务后重试。'
    }
  } finally {
    sessionBusy.value = false
  }
}
onMounted(() => sessions())
</script>

<template>
  <div class="security-grid">
    <form novalidate class="home-card password-form" @submit.prevent="save">
      <header>
        <h1><HomeIcon name="lock"/>修改密码</h1>
        <RouterLink class="quiet-link" :to="account.role === 'USER' ? '/profile' : '/home'">
          <HomeIcon name="back"/>{{ account.role === 'USER' ? '我的星球' : '首页' }}
        </RouterLink>
      </header>
      <p class="security-hint">修改后，所有设备都需要使用新密码重新登录。</p>
      <input type="text" autocomplete="username" name="username" :value="account.username" hidden readonly>
      <div v-for="field in fields" :key="field.key" class="password-field">
        <label :for="field.key">{{ field.label }}</label>
        <div class="input-wrap" :class="{ 'has-error': touched[field.key] && errors[field.key] }">
          <HomeIcon name="lock" class="input-icon"/>
          <input v-model="form[field.key]" :id="field.key" :name="field.key" :type="visible[field.key] ? 'text' : 'password'"
            :placeholder="field.placeholder" :autocomplete="field.key === 'currentPassword' ? 'current-password' : 'new-password'"
            :readonly="saving" :aria-invalid="touched[field.key] && !!errors[field.key]"
            :aria-describedby="field.key + '-note'" required @input="edited(field.key)" @blur="touched[field.key] = true">
          <button class="password-toggle" type="button" :aria-label="(visible[field.key] ? '隐藏' : '显示') + field.label"
            :aria-pressed="visible[field.key]" @click="visible[field.key] = !visible[field.key]">
            <HomeIcon :name="visible[field.key] ? 'eye-off' : 'eye'"/>
          </button>
        </div>
        <div :id="field.key + '-note'" aria-live="polite">
          <p class="field-error" v-if="touched[field.key] && errors[field.key]">{{ errors[field.key] }}</p>
          <p v-else-if="field.key === 'newPassword'" class="password-rule">8–32 位，包含英文字母和数字，不能有空白字符。</p>
        </div>
      </div>
      <p class="field-error" v-if="saveError" role="alert">{{ saveError }}</p>
      <p v-if="serviceMissing" role="alert" class="field-error">账号安全接口尚未加载。请重启 Spring Boot 后端，再重新登录。</p>
      <button class="home-action" type="submit" :disabled="saving || sessionBusy || serviceMissing">
        {{ saving ? '正在修改…' : '确认修改并重新登录' }}<HomeIcon name="arrow"/>
      </button>
    </form>

    <aside class="security-aside">
      <section class="home-card security-account">
        <div class="account-banner">
          <OrbitSky/>
          <AccountAvatar :avatar="home.planet.details?.info.avatar"/>
          <div><p>当前账号</p><h2>{{ home.nickname }}</h2></div>
        </div>
        <dl>
          <div><dt>登录账号</dt><dd>{{ account.username }}</dd></div>
          <div><dt>注册邮箱</dt>
            <dd>{{ emailLabel }}
              <button type="button" :aria-label="showEmail ? '隐藏邮箱' : '显示邮箱'" :aria-pressed="showEmail" @click="showEmail = !showEmail">
                <HomeIcon :name="showEmail ? 'eye-off' : 'eye'"/>
              </button>
            </dd>
          </div>
        </dl>
      </section>
      <section class="home-card session-card">
        <header>
          <h2><HomeIcon name="orbit"/>登录管理</h2>
          <button class="quiet-link" :disabled="sessionBusy || saving" @click="sessions()"><HomeIcon name="refresh"/>刷新</button>
        </header>
        <p class="security-hint" v-if="otherCount !== null">
          {{ otherCount ? '除当前浏览器外，还有 ' + otherCount + ' 个登录会话。' : '目前只有当前浏览器处于登录状态。' }}
        </p>
        <p class="security-hint" v-else-if="sessionBusy">正在读取登录状态…</p>
        <p v-if="sessionNotice" class="session-notice" role="status">{{ sessionNotice }}</p>
        <p v-if="sessionError" class="field-error" role="alert">{{ sessionError }}</p>
        <div v-if="confirmExit" class="confirm-exit">
          <p>确定退出其他登录？当前浏览器会保持登录。</p>
          <button class="outline-action" @click="confirmExit = false">取消</button>
          <button class="home-action" @click="sessions(true)">确认退出</button>
        </div>
        <button v-else class="outline-action" :disabled="sessionBusy || saving || !otherCount" @click="confirmExit = true">
          <HomeIcon name="logout"/>退出其他登录
        </button>
      </section>
    </aside>
  </div>
</template>

<style scoped>
.security-grid { display:grid; grid-template-columns:minmax(0,1.35fr) minmax(315px,1fr); gap:var(--gap); align-items:start; }
.security-aside { display:grid; gap:var(--gap); min-width:0; }
.password-form { padding:clamp(24px,3.1vw,44px); }
.password-form h1 { display:flex; align-items:center; gap:10px; font-size:22px; color:var(--color-title); }
.password-form h1 .icon { color:var(--primary-ink); width:22px; height:22px; }
.security-hint { font-size:14px; color:var(--color-body); margin-top:12px; line-height:1.8; }
.password-field { margin-top:24px; }
.password-field label { display:block; margin-bottom:8px; color:var(--color-title); }
.password-form .input-icon { margin-left:16px; width:17px; color:var(--color-input-icon); }
.password-rule, .security-grid .field-error, .session-notice { font-size:13px; margin-top:8px; }
.password-rule { color:var(--color-body); }
.session-notice { color:var(--primary-ink); }
.password-form .home-action { width:100%; margin-top:30px; }
.security-account { padding:0; overflow:hidden; }
.account-banner { position:relative; isolation:isolate; display:flex; align-items:center; gap:16px; padding:27px var(--pad); background:var(--hero-fill); }
.account-banner .avatar-art { width:60px; height:60px; box-shadow:0 0 0 4px var(--color-glass); }
.account-banner h2 { font-size:21px; overflow-wrap:anywhere; line-height:1.5; }
.account-banner p { color:var(--primary-ink); font-size:12px; letter-spacing:1px; }
.security-account dl { margin:0; padding:6px var(--pad); }
.security-account dl div { display:flex; align-items:center; justify-content:space-between; gap:16px; padding:15px 0; }
.security-account dl div + div { border-top:1px solid var(--color-border-soft); }
.security-account dt { flex:none; font-size:13px; color:var(--color-body); }
.security-account dd { display:flex; align-items:center; gap:8px; margin:0; font-size:14px; overflow-wrap:anywhere; }
.security-account dd button { padding:4px; color:var(--color-muted); }
.security-account dd .icon { width:16px; height:16px; }
.session-card > .outline-action, .confirm-exit { margin-top:20px; }
.confirm-exit p { margin-bottom:12px; }
.confirm-exit .home-action { margin-left:10px; min-height:42px; }
@media (max-width:785px) {
  .security-grid { grid-template-columns:minmax(0,1fr); }
  .password-form { padding:22px 18px; }
  .password-form h1 { font-size:19px; }
  .password-field { margin-top:17px; }
}
</style>
