<script setup lang="ts">
import { computed, nextTick, ref, shallowRef } from 'vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import { mbtiLabel } from '@/mbti'
import CharacterArt from './CharacterArt.vue'
import { groups, stories, type Resident } from './residents'

const dialog = ref<HTMLDialogElement>()
const selection = shallowRef<readonly Resident[]>([])
const index = ref(0)
const person = computed(() => selection.value[index.value])

async function open(resident: Resident, list: readonly Resident[] = [resident]) {
  selection.value = list
  index.value = list.findIndex(item => item.code === resident.code)
  await nextTick()
  dialog.value?.showModal()
}

function step(direction: number) {
  const count = selection.value.length
  if (count < 2) return
  index.value = (index.value + count + direction) % count
}

defineExpose({ open })
</script>

<template>
  <dialog ref="dialog" class="home-dialog resident-dialog" :data-mbti="person?.group"
    :aria-label="person ? mbtiLabel(person.code) + ' 人物介绍' : '人物介绍'"
    @click.self="dialog?.close()" @close="selection = []" @keydown.left.prevent="step(-1)" @keydown.right.prevent="step(1)">
    <div v-if="person" class="resident-content">
      <div class="resident-heading">
        <div aria-live="polite">
          <p>{{ groups[person.group] }} · {{ person.group }}</p>
          <h3>{{ mbtiLabel(person.code) }}</h3>
        </div>
        <button class="dismiss" type="button" aria-label="关闭预览" autofocus @click="dialog?.close()">
          <HomeIcon name="close"/>
        </button>
      </div>
      <div class="resident-stage">
        <CharacterArt :key="person.code" :person="person"/>
        <template v-if="selection.length > 1">
          <button type="button" aria-label="上一位" @click="step(-1)"><HomeIcon name="back"/></button>
          <button type="button" aria-label="下一位" @click="step(1)"><HomeIcon name="right"/></button>
        </template>
      </div>
      <div class="resident-story">
        <strong>{{ stories[person.code].title }}</strong>
        <span class="traits">{{ stories[person.code].traits }}</span>
        <span v-if="selection.length > 1">{{ index + 1 }} / {{ selection.length }}</span>
      </div>
      <p>{{ stories[person.code].intro }}</p>
      <div class="resident-tip">
        <HomeIcon name="chat"/><div><strong>相处小提示</strong><p>{{ stories[person.code].chat }}</p></div>
      </div>
    </div>
  </dialog>
</template>

<style scoped>
.resident-dialog { margin: auto; width: min(470px, calc(100vw - 28px)); max-height: calc(100dvh - 32px); }
.resident-content { padding: clamp(16px, 3.5vw, 24px); font-size: 14px; line-height: 1.75; color: var(--color-text); }
.resident-heading, .resident-story { display: flex; align-items: center; justify-content: space-between; }
.resident-heading p { color: var(--mbti-ink); font-size: 12px; font-weight: 600; letter-spacing: .08em; }
.resident-heading h3 { color: var(--color-title); font-size: 21px; margin: 2px 0 0; line-height: 1.35; }
.resident-content button {
  display: grid; place-items: center; width: 36px; height: 36px; border-radius: 50%;
  color: var(--color-body); background: var(--color-surface-muted);
}
.resident-content button:hover { background: var(--mbti-tint); color: var(--mbti-ink); }
.resident-stage {
  position: relative; margin: 16px 0; padding: 6px 0; border-radius: 15px;
  background: radial-gradient(ellipse at 50% 55%, color-mix(in srgb, var(--mbti-tint) 78%, transparent), transparent 72%), var(--color-surface-muted);
}
.resident-stage :deep(svg:not(.icon)) { width: min(100%, 330px, 45vh); margin: auto; }
.resident-stage button { position: absolute; top: calc(50% - 18px); left: 6px; background: var(--color-card); border: 1px solid var(--color-border-soft); }
.resident-stage button:last-child { right: 6px; left: auto; }
.resident-stage .icon { width: 16px; height: 16px; }
.resident-story { margin-bottom: 6px; font-size: 16px; color: var(--color-title); flex-wrap: wrap; gap: 4px 12px; }
.resident-story span { color: var(--color-muted); font-size: 12px; font-variant-numeric: tabular-nums; }
.resident-story .traits { color: var(--mbti-ink); margin-right: auto; }
@media (max-width: 360px) { .resident-story .traits { order: 1; width: 100%; } }
.resident-tip {
  display: flex; gap: 9px; align-items: flex-start; margin-top: 16px; padding: 12px 14px;
  border-radius: 12px; background: color-mix(in srgb, var(--mbti-tint) 67%, transparent); font-size: 13px;
}
.resident-tip strong, .resident-tip .icon { color: var(--mbti-ink); }
.resident-tip .icon { margin-top: 3px; width: 17px; height: 17px; }
</style>
