<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import * as api from '@/api/profile'
import { useOnboarding } from './useOnboarding'
import { mbtiGroup, mbtiLabel } from '@/mbti'

const route = useRoute()
const { profiles, router, busy, error, conflict, run, home, pause } = useOnboarding()
const result = ref<api.Assessment>()
const choices = ref<string[]>([])
const adjusting = ref(false)
const type = computed(() => choices.value.join(''))
const pending = computed(() => choices.value.includes('?'))
const names: Record<string, string> = { E:'外向', I:'内向', S:'实感', N:'直觉', T:'思考', F:'情感', J:'判断', P:'知觉' }

function load() {
  run(async () => {
    const data = await api.read(Number(route.params.id))
    profiles.current = data.profile
    if (data.status !== 'PENDING') {
      await router.replace({ name: 'home' })
      return
    }
    result.value = data
    choices.value = data.dimensions.map(d => d.suggestion)
  })
}
onMounted(load)

function decide(adopt: boolean) {
  run(async () => {
    const record = result.value!
    await home(await api.decide(record.id, record.profile.revision, adopt ? type.value : undefined))
  })
}
</script>

<template>
  <section class="login-card journey-card quiz-card result-card">
    <template v-if="result">
      <div class="quiz-bar">
        <span>我的四维倾向</span>
        <button :disabled="busy" @click="pause">稍后确认</button>
      </div>
      <h1 aria-live="polite" :data-mbti="mbtiGroup(type)">{{ mbtiLabel(type) }}</h1>
      <p v-if="pending">标有「待确认」的维度接近中点，请选择你更认同的一端。</p>
      <p v-else>百分比只表示这次作答的倾向。确认采用后才会更新你的档案。</p>
      <div v-for="(d, i) in result.dimensions" :key="d.axis" class="dimension">
        <button v-for="(letter, side) in d.axis.split('')" :key="letter" :aria-pressed="choices[i] === letter"
          :disabled="busy || (!adjusting && d.suggestion !== '?')" @click="choices[i] = letter">
          <b>{{ letter }}</b> {{ names[letter] }} {{ side ? d.secondPercent : 100 - d.secondPercent }}%
        </button>
        <div class="axis-meter">
          <span v-if="d.suggestion === '?'">{{ choices[i] === '?' ? '待确认' : '已选择' }}</span>
          <div><i :style="{ width: (100 - d.secondPercent) + '%' }"></i></div>
        </div>
      </div>
      <button class="login-button" :disabled="busy || pending" @click="decide(true)">采用这个结果</button>
      <div class="result-actions">
        <button class="journey-link" :disabled="busy" @click="adjusting = !adjusting">{{ adjusting ? '完成调整' : '调整选择' }}</button>
        <button class="journey-link" :disabled="busy" @click="decide(false)">暂不采用</button>
      </div>
      <div class="journey-note">试填版 · 仅供自我探索。暂不采用会保留原档案。</div>
    </template>
    <p v-else-if="busy" role="status">正在读取你的问卷结果…</p>
    <p v-if="error" role="alert">{{ error }}
      <button v-if="conflict" @click="router.go(0)">刷新</button>
      <button v-else-if="!result" @click="load">重试</button>
    </p>
    <button v-if="!result && !busy" class="journey-link" @click="pause">先去首页</button>
  </section>
</template>
