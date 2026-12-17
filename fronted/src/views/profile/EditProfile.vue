<script setup lang="ts">
import { computed, ref } from 'vue'
import { onBeforeRouteLeave, useRoute, useRouter } from 'vue-router'
import AccountAvatar from '@/components/home/AccountAvatar.vue'
import OrbitSky from '@/components/home/OrbitSky.vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import { ApiError } from '@/api/http'
import { presetAvatars, saveDetails, type PersonalInfo } from '@/api/personalInfo'
import { useAuthStore } from '@/stores/auth'
import type { HomeState } from '@/views/home/home'
import TagChoices from './TagChoices.vue'
import { cropAvatar } from './avatar'
import '@/styles/personal.css'
import { mbtiLabel, mbtiGroup } from '@/mbti'

const props = defineProps<{ home: HomeState }>()
const profiles = props.home.planet
const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const welcome = route.query.welcome === '1'
const details = profiles.details!
const initial = {
  ...details.info,
  nickname: props.home.nickname,
  interests: [...details.info.interests],
  goals: [...details.info.goals],
}
const form = ref<PersonalInfo>({ ...initial })
const upload = ref<HTMLInputElement>()
const preparing = ref(false)
const saving = ref(false)
const error = ref('')
const photoError = ref('')
const conflict = ref(false)
const finished = ref(false)
const dirty = computed(() => JSON.stringify(form.value) !== JSON.stringify(initial))
const name = computed(() => form.value.nickname.trim())
const now = new Date()
const today = new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10)
const genderOptions = ['未填写', '男', '女', '其他'] as const

async function selectFile() {
  const file = upload.value?.files?.[0]
  if (!file) return
  photoError.value = ''
  preparing.value = true
  try {
    form.value.avatar = await cropAvatar(file)
  } catch (e) {
    photoError.value = e instanceof DOMException ? '无法读取图片，请尝试另一张。'
      : e instanceof Error ? e.message : '选择头像失败，请重试。'
  } finally {
    if (upload.value) upload.value.value = ''
    preparing.value = false
  }
}

onBeforeRouteLeave(to => {
  if (finished.value || !auth.user || to.name === 'login') return
  if (saving.value) return false
  if (dirty.value) return window.confirm('资料还没有保存，确定放弃本次修改吗？')
})

function cancel() {
  router.replace({ name: welcome || route.query.from === 'home' ? 'home' : 'my-planet' })
}

async function save() {
  if (preparing.value || saving.value || conflict.value || !name.value) return
  error.value = ''
  saving.value = true
  try {
    const saved = await saveDetails({ ...form.value, nickname: name.value, birthday: form.value.birthday || null })
    if (auth.user?.id !== props.home.account.id) return
    profiles.details = saved
    finished.value = true
    await router.replace({ name: welcome ? 'home' : 'my-planet' })
  } catch (e) {
    if (e instanceof ApiError && e.status === 401) {
      auth.user = null
      await router.replace({ name: 'login' })
      return
    }
    conflict.value = e instanceof ApiError && e.status === 409
    error.value = e instanceof ApiError ? e.message : '暂时无法保存，填写的内容仍在，请重试。'
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="edit-columns">
    <form class="home-card personal-editor" @submit.prevent="save">
      <header>
        <h1>{{ details.info.revision ? '编辑个人资料' : '让大家认识你' }}</h1>
        <button type="button" class="quiet-link" :disabled="saving" @click="cancel">
          {{ welcome ? '稍后完善' : '取消' }}<HomeIcon name="right"/>
        </button>
      </header>
      <fieldset class="info-fields" :disabled="saving">
        <div class="avatar-row">
          <button type="button" class="avatar-upload" aria-label="上传自定义头像" :disabled="preparing" @click="upload?.click()">
            <AccountAvatar :avatar="form.avatar"/><span><HomeIcon name="edit"/></span>
          </button>
          <div>
            <div class="preset-row">
              <button type="button" class="upload-link" :disabled="preparing" @click="upload?.click()">
                {{ preparing ? '读取中…' : '上传头像' }}
              </button>
              <button v-for="(label, value) in presetAvatars" :key="value" type="button" class="preset-option"
                :aria-label="label" :title="label" :aria-pressed="form.avatar === value" :disabled="preparing"
                @click="form.avatar = value; photoError = ''"><AccountAvatar :avatar="value"/></button>
            </div>
            <input hidden ref="upload" type="file" accept="image/jpeg,image/png,image/webp" @change="selectFile">
            <p v-if="photoError" class="photo-failure" role="alert">{{ photoError }}</p>
            <p v-else>JPG、PNG 或 WebP，最大 5 MB，居中裁剪</p>
          </div>
        </div>
        <label class="info-input">昵称 <span>{{ form.nickname.length }} / 20</span>
          <input v-model="form.nickname" name="nickname" placeholder="你想被怎样称呼？" maxlength="20" required autocomplete="nickname">
        </label>
        <p v-if="!name" class="photo-failure">请填写昵称</p>
        <div class="info-pair">
          <fieldset class="gender-options">
            <legend>性别</legend>
            <div>
              <button v-for="gender in genderOptions" :key="gender" type="button" :aria-pressed="form.gender === gender"
                @click="form.gender = gender">{{ gender }}</button>
            </div>
          </fieldset>
          <label class="info-input">生日 <span>选填</span>
            <input type="date" v-model="form.birthday" min="1900-01-01" :max="today" name="birthday">
          </label>
        </div>
        <label class="info-input">个人简介 <span>{{ form.bio.length }} / 120</span>
          <textarea v-model="form.bio" maxlength="120" name="bio" rows="2" placeholder="比如，喜欢散步、拍照和收集日落。"></textarea>
        </label>
        <TagChoices label="兴趣爱好" :options="details.interestOptions" :limit="6" v-model="form.interests"/>
        <TagChoices class="goals" label="交流目的" :options="details.goalOptions" :limit="3" v-model="form.goals"/>
      </fieldset>
      <p v-if="error" class="save-failure" role="alert">{{ error }}
        <button v-if="conflict" type="button" @click="router.go(0)">重新加载</button>
      </p>
      <div class="edit-actions">
        <button type="button" class="outline-action" :disabled="saving" @click="cancel">{{ welcome ? '先去首页' : '取消' }}</button>
        <button class="home-action" type="submit" :disabled="!name || saving || preparing || conflict">
          <HomeIcon name="check"/>{{ saving ? '保存中…' : welcome ? '保存并进入首页' : '保存资料' }}
        </button>
      </div>
    </form>

    <aside class="preview-panel">
      <section class="home-card namecard">
        <div class="namecard-sky">
          <OrbitSky/>
          <span><HomeIcon name="sparkle"/>名片预览</span>
          <div class="namecard-orbit"></div>
        </div>
        <div class="portrait-halo"><AccountAvatar :avatar="form.avatar"/></div>
        <h2>{{ name || home.account.username }}</h2>
        <p class="planet-id">星球编号 · {{ String(home.account.id).padStart(6, '0') }}</p>
        <div v-if="profiles.current?.type" class="type-choice" :data-mbti="mbtiGroup(profiles.current.type)">
          <HomeIcon name="leaf"/>{{ mbtiLabel(profiles.current.type) }}
        </div>
        <p class="member-bio">{{ form.bio.trim() || '写下几句话，介绍一下自己吧。' }}</p>
        <div v-if="form.interests.length" class="personal-tags">
          <span v-for="tag in form.interests" :key="tag">{{ tag }}</span>
        </div>
        <div v-if="form.goals.length" class="preview-goals">
          <HomeIcon name="chat"/>{{ form.goals.join(' · ') }}
        </div>
      </section>
      <p class="preview-note"><HomeIcon name="lock"/>当前资料仅自己可见。性别和生日不会显示在名片上。</p>
      <RouterLink class="home-card security-link" to="/profile/security">
        <HomeIcon name="lock"/>
        <span><strong>账号安全</strong><span>修改密码、管理其他登录</span></span>
        <HomeIcon name="right"/>
      </RouterLink>
    </aside>
  </div>
</template>
