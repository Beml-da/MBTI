<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import * as api from '@/api/profile'
import { useOnboarding } from './useOnboarding'

const { profiles, router, busy, error, conflict, run, pause } = useOnboarding()
const quiz = ref<api.Assessment>()
const index = ref(0)
const unsaved = ref<number>()
const current = computed(() => quiz.value?.questions[index.value])
const savedCount = computed(() => Object.keys(quiz.value?.answers || {}).length)
const options = ['明显偏 A', '略偏 A', '两边相近', '略偏 B', '明显偏 B']

function load() {
  run(async () => {
    const draft = await api.start()
    profiles.current = draft.profile
    if (draft.status === 'PENDING') {
      await router.replace({ name: 'result', params: { id: draft.id } })
      return
    }
    const first = draft.questions.findIndex(q => !draft.answers[q.questionNo])
    index.value = first < 0 ? draft.questions.length - 1 : first
    quiz.value = draft
  })
}
onMounted(load)

function select(option: number) {
  run(async () => {
    const record = quiz.value!
    const number = current.value!.questionNo
    unsaved.value = option
    record.answers[number] = await api.answer(record.id, number, option)
    unsaved.value = undefined
  })
}

function next() {
  const record = quiz.value!
  if (index.value < record.questions.length - 1) {
    index.value++
    return
  }
  const gap = record.questions.findIndex(q => !record.answers[q.questionNo])
  if (gap >= 0) {
    index.value = gap
    return
  }
  run(async () => {
    const result = await api.submit(record.id)
    profiles.current = result.profile
    await router.replace({ name: 'result', params: { id: record.id } })
  })
}
</script>

<template>
  <section class="login-card journey-card quiz-card">
    <template v-if="quiz && current">
      <div class="quiz-bar">
        <span>第 <strong>{{ index + 1 }}</strong> / {{ quiz.questions.length }} 题</span>
        <button :disabled="busy || !!unsaved" @click="pause">暂停，先去首页</button>
      </div>
      <progress :value="savedCount" :max="quiz.questions.length" aria-label="已保存题数"/>
      <h1 aria-live="polite">{{ current.scenario }}</h1>
      <p>两种做法中，哪一种更像平时的你？</p>
      <div class="poles">
        <div><b>A</b>{{ current.optionA }}</div>
        <div><b>B</b>{{ current.optionB }}</div>
      </div>
      <div class="scale" role="group" aria-label="选择符合程度">
        <button v-for="(text, n) in options" :key="n" :disabled="busy"
          :aria-pressed="(unsaved ?? quiz.answers[current.questionNo]) === n + 1" @click="select(n + 1)">
          <span aria-hidden="true"></span>{{ text }}
        </button>
      </div>
      <div class="journey-note" role="status">
        {{ unsaved ? (busy ? '正在保存…' : '当前选择尚未保存') : '已保存 ' + savedCount + ' 题' }}
      </div>
      <div class="quiz-actions">
        <button class="secondary-action" :disabled="busy || !!unsaved || index === 0" @click="index--">上一题</button>
        <button class="login-button" :disabled="busy || !!unsaved || !quiz.answers[current.questionNo]" @click="next">
          {{ index === quiz.questions.length - 1 ? '提交并查看结果' : '下一题' }}
          <svg class="icon" aria-hidden="true"><use href="#icon-arrow"/></svg>
        </button>
      </div>
      <div class="journey-note">基于 MBTI 维度的人格偏好问卷 · 试填版，仅供自我探索</div>
    </template>
    <p v-else-if="busy" role="status">正在读取你的答题进度…</p>
    <p v-if="error" role="alert">{{ error }}
      <button v-if="conflict" @click="router.go(0)">刷新</button>
      <button v-else-if="unsaved" @click="select(unsaved)">重试保存</button>
      <button v-else-if="!quiz" @click="load">重试</button>
    </p>
    <button v-if="!quiz && !busy" class="journey-link" @click="pause">先去首页</button>
  </section>
</template>
