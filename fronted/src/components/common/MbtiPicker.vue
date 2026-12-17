<script setup lang="ts">
import { personalities, mbtiLabel } from '@/mbti'

defineProps<{ disabled?: boolean }>()
const selected = defineModel<string>({ required: true })
</script>

<template>
  <div class="personality-grid" role="group" aria-label="16 种人格类型">
    <button v-for="item in personalities" :key="item.code" type="button" :disabled="disabled"
      :data-mbti="item.group" :aria-label="mbtiLabel(item.code)" :aria-pressed="selected === item.code"
      @click="selected = item.code">
      <span>{{ item.name }}</span>
      <b>{{ item.code }}</b>
    </button>
  </div>
</template>

<style scoped>
.personality-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 8px; margin: 12px 0 20px; }
.personality-grid button {
  position: relative;
  display: grid;
  justify-items: center;
  align-content: center;
  gap: 4px;
  background: var(--mbti-tint);
  border: 1px solid color-mix(in srgb, var(--mbti-ink) 20%, transparent);
  border-radius: 11px;
  font-size: 13px;
  line-height: 1.3;
  min-height: 58px;
  padding: 7px 0;
}
.personality-grid b { font: 600 12px/1.3 Arial, sans-serif; letter-spacing: .08em; }
.personality-grid button:hover:not(:disabled) { border-color: var(--mbti-ink); }
.personality-grid button[aria-pressed="true"] {
  border-color: var(--mbti-ink);
  box-shadow: inset 0 0 0 1px var(--mbti-ink);
  font-weight: 600;
}
.personality-grid button[aria-pressed="true"]::after {
  content: '';
  position: absolute;
  width: 6px;
  height: 6px;
  top: 5px;
  right: 5px;
  background: var(--mbti-ink);
  border-radius: 50%;
}
@media (max-width: 480px) {
  .personality-grid { gap: 6px; }
  .personality-grid button { font-size: 12px; }
}
</style>
