<script setup lang="ts">
import { computed, ref } from 'vue'
import PlanetIllustration from '@/components/planet/PlanetIllustration.vue'
import { clearType, manual } from '@/api/profile'
import { homeKey } from '@/views/home/home'
import MbtiPicker from '@/components/common/MbtiPicker.vue'
import { mbtiGroup, mbtiLabel } from '@/mbti'
import { useOnboarding } from './useOnboarding'

const { auth, profiles, router, busy, error, conflict, run, home, pause } = useOnboarding()
const profile = computed(() => profiles.current!)
const picking = ref(false)
const chosen = ref(profile.value.type || '')
const clearing = ref(false)
const legacy = computed(() => {
  if (profile.value.type) return ''
  try {
    const value = JSON.parse(localStorage.getItem(homeKey(auth.user!)) || '{}')?.type
    return mbtiGroup(value) ? value : ''
  } catch {
    return ''
  }
})
const startLabel = computed(() => profile.value.progressStatus ? profiles.entryLabel
  : profile.value.type ? '重新探索我的人格' : '开始探索我的人格')

function choose(type: string) {
  run(async () => home(await manual(profile.value.revision, type)))
}

function clear() {
  run(async () => home(await clearType(profile.value.revision)))
}
</script>

<template>
  <div class="welcome-journey">
    <section class="welcome-panel">
      <div class="intro-tag"><span class="status-dot"></span>我的人格星球</div>
      <h1>每一颗星球，<br>都有自己的<span>轨迹。</span></h1>
      <div class="journey-planet"><PlanetIllustration animated /></div>
    </section>

    <section class="login-card journey-card" aria-live="polite">
      <svg class="icon journey-spark" aria-hidden="true"><use href="#icon-sparkle"/></svg>
      <p class="welcome-eyebrow">DISCOVER YOUR PLANET</p>
      <template v-if="clearing">
        <h2>清除当前的 <span :data-mbti="mbtiGroup(profile.type)">{{ mbtiLabel(profile.type || '') }}</span> 标签？</h2>
        <p>首页将不再展示人格类型，之前的问卷记录会保留。</p>
        <button class="secondary-action" :disabled="busy" @click="clear">确认清除</button>
        <button class="journey-link" :disabled="busy" @click="clearing = false">取消</button>
      </template>
      <template v-else-if="picking">
        <h2>选择你认同的类型</h2>
        <p>选择后会保存到你的账号，以后也可以修改。</p>
        <MbtiPicker v-model="chosen" :disabled="busy"/>
        <button class="login-button" :disabled="!chosen || busy || chosen === profile.type" @click="choose(chosen)">
          {{ chosen === profile.type ? '已选择 ' : '确认选择 ' }}{{ mbtiLabel(chosen) }}
        </button>
        <button class="journey-link" :disabled="busy" @click="picking = false; error = ''">返回</button>
      </template>
      <template v-else>
        <h2>{{ profile.type ? '我的人格档案' : '想怎样认识自己的星球？' }}</h2>
        <p v-if="profile.type">当前类型为 <strong :data-mbti="mbtiGroup(profile.type)">{{ mbtiLabel(profile.type) }}</strong> · {{ profiles.sourceLabel }}。确认新的选择后，档案才会更新。</p>
        <p v-else>从日常的小选择里，看看自己更自然的一面。<br>没有标准答案，按平时的习惯来就好。</p>
        <div v-if="legacy" class="legacy-type">
          <span>这台设备上曾选择 <strong :data-mbti="mbtiGroup(legacy)">{{ mbtiLabel(legacy) }}</strong></span>
          <button :disabled="busy" @click="choose(legacy)">沿用此类型</button>
        </div>
        <button class="login-button" :disabled="busy" @click="router.replace({ name: 'assessment' })">
          {{ startLabel }}<svg class="icon" aria-hidden="true"><use href="#icon-arrow"/></svg>
        </button>
        <div class="journey-note" v-if="profile.progressStatus !== 'PENDING'">32 道日常情境题 · 自动保存，随时续答</div>
        <button class="secondary-action" :disabled="busy" @click="picking = true; error = ''">
          <svg class="icon" aria-hidden="true"><use href="#icon-orbit"/></svg>
          {{ profile.type ? '手动修改类型' : '我已知道自己的类型' }}
        </button>
        <button v-if="profile.type" class="journey-link" :disabled="busy" @click="clearing = true">清除选择</button>
        <button class="journey-link" :disabled="busy" @click="pause">{{ profile.type ? '返回首页' : '稍后再说' }}</button>
        <div class="journey-note" v-if="!profile.type">以后可以从「我的星球」回来</div>
      </template>
      <p v-if="error" role="alert">{{ error }} <button v-if="conflict" @click="router.go(0)">刷新</button></p>
    </section>
  </div>
</template>
