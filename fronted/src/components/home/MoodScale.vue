<script setup lang="ts">
import { useId } from 'vue'

defineProps<{ modelValue?: number }>()
const emit = defineEmits<{ 'update:modelValue': [score: number] }>()
const id = useId()
const faces = [
  { label: '低落', start: '#afcdf9', end: '#7494d6', mouth: 'M20 35Q25 29 30 35', eye: 'M14 23l5-2m12 0 5 2' },
  { label: '有点累', start: '#cfc0ef', end: '#9881d5', mouth: 'M22 33h6', eye: 'M14 24q3 2 6 0m10 0q3 2 6 0' },
  { label: '平静', start: '#a8ebd3', end: '#6bb8a9', mouth: 'M21 31q4 3 8 0', eye: 'M17 23v2m16-2v2' },
  { label: '开心', start: '#ffe8a3', end: '#edb15c', mouth: 'M19 30q6 8 12 0', eye: 'M16 23v2m18-2v2' },
  { label: '超棒', start: '#ffc9c3', end: '#e88a9d', mouth: 'M18 30q7 15 14 0Z', eye: 'M13 25q3-6 6 0m12 0q3-6 6 0' },
]
</script>

<template>
  <div class="mood-scale" role="group" aria-label="选择心情">
    <button v-for="(face, i) in faces" :key="face.label" type="button" :aria-pressed="modelValue === i+1"
      :style="{ '--tone': face.end }" @click="emit('update:modelValue', i+1)">
      <svg viewBox="0 0 50 50" aria-hidden="true">
        <defs>
          <radialGradient :id="id+'-'+i" cx=".36" cy=".25" r=".78">
            <stop :stop-color="face.start"/><stop offset="1" :stop-color="face.end"/>
          </radialGradient>
        </defs>
        <circle cx="25" cy="25" r="22" :fill="'url(#'+id+'-'+i+')'"/>
        <path d="M11 16Q14 10 20 10" stroke="#fff" stroke-width="2.5" stroke-linecap="round" opacity=".36" fill="none" />
        <g stroke="#302337" opacity=".84" stroke-linecap="round" stroke-linejoin="round">
          <path :d="face.eye" fill="none" :stroke-width="i===2||i===3 ? 3.3 : 2.3"/>
          <path :d="face.mouth" :fill="i === 4 ? '#614054' : 'none'" stroke-width="2.25"/>
        </g>
        <path v-if="!i" d="M13 26q-6 8 0 8t0-8Z" fill="#d9f2ff"/>
        <path v-else d="M11 29h3m22 0h3" stroke="#ec737b" stroke-width="3.5" opacity=".55" stroke-linecap="round"/>
      </svg>
      {{ face.label }}
    </button>
  </div>
</template>

<style scoped>
.mood-scale { display: flex; align-items: center; justify-content: space-between; gap: 2px; }
.mood-scale button { position: relative; flex: 0 1 53px; display: grid; justify-items: center; gap: 7px; font-size: 12px; color: var(--color-body); border: 0; background: none; padding: 0; border-radius: 10px; white-space: nowrap; }
svg { width: min(100%,43px); border-radius: 50%; transition: transform .2s; }
button:hover svg, button[aria-pressed=true] svg { transform: translateY(-3px); }
button[aria-pressed=true] svg { box-shadow: 0 0 0 1.5px var(--tone), 0 2px 16px color-mix(in srgb,var(--tone) 23%, transparent); }
button[aria-pressed=true] { color: var(--color-title); font-weight: 600; }
</style>
