<script setup lang="ts">
import { useId } from 'vue'
const palettes = {
  lilac: ['#6458a5','#e5bfea','#ab85ca','#685797','#44386a'],
  sea: ['#467291','#c6e5d3','#79afae','#407983','#23495b'],
  dawn: ['#bd7194','#ffe2aa','#e69881','#965575','#5e436d'],
  blue: ['#394e97','#d0c9fb','#8291d4','#595fa4','#2c366d'],
  bot: ['#8871c6','#cdb7fa','#ae98dc','#6d578e','#523f70'],
}
defineProps<{ kind: keyof typeof palettes }>()
const id = useId()
</script>

<template>
  <svg viewBox="0 0 80 80" class="avatar-art" aria-hidden="true">
    <defs>
      <linearGradient :id="id" x2="0" y2="1">
        <stop :stop-color="palettes[kind][0]" />
        <stop offset=".69" :stop-color="palettes[kind][1]" />
      </linearGradient>
    </defs>
    <path :fill="'url(#'+id+')'" d="M0 0h80v80H0z"/>
    <g fill="#fff4d5">
      <path d="m17 15 1.3 4L22 20l-3.7 1-1.3 4-1.2-4L12 20l3.8-1zM63 10l1 3 3 1-3 1-1 3-1-3-3-1 3-1Z"/>
      <circle cx="31" cy="10" r=".9"/><circle cx="70" cy="29" r="1"/><circle cx="9" cy="35" r="1.4"/>
    </g>
    <g v-if="kind === 'bot'">
      <path stroke="#f4eeff" stroke-width="3" d="M40 25V13"/>
      <circle cx="40" cy="13" r="4" fill="#ffe2a6"/>
      <rect x="10" y="37" width="60" height="15" rx="7" fill="#eee3ff"/>
      <rect x="16" y="23" width="48" height="40" rx="18" fill="#fffaff"/>
      <rect x="22" y="33" width="36" height="22" rx="10" fill="#675190"/>
      <path stroke="#fff" stroke-width="3.8" stroke-linecap="round" d="M32 42v4m16-4v4"/>
      <path stroke="#f6bfd3" stroke-width="2" stroke-linecap="round" d="M26 47h2m24 0h2"/>
    </g>
    <g v-else>
      <circle cx="49" cy="30" r="15" fill="#fff5d9" opacity=".15"/>
      <circle cx="49" cy="30" r="10" fill="#fff5df"/>
      <path d="M0 48 19 34 30 42 37 37 47 44 58 37 80 50V80H0Z" :fill="palettes[kind][2]"/>
      <path d="M0 44 17 48 35 56 54 45 63 45 80 32V80H0Z" :fill="palettes[kind][3]"/>
      <path d="M0 56H80V80H0Z" :fill="palettes[kind][1]" opacity=".64"/>
      <path d="M34 58h26m-19 3h13m-21 3h26m-17 3h8" stroke="#fff0db" stroke-linecap="round" opacity=".8"/>
      <path d="M0 49 9 58 13 57 19 61 28 63 49 80H0ZM80 52 68 62 58 65 39 80h41Z" :fill="palettes[kind][4]"/>
      <path d="m18 42-4 10h2l-5 8h14l-5-8h2Zm-8-5-5 11h3L1 58h17l-6-10h3Zm58 10-5 12h2l-4 6h14l-5-6h3Z" :fill="palettes[kind][4]"/>
    </g>
  </svg>
</template>

<style scoped>
.avatar-art { display: block; border-radius: 50%; flex: none; width: 48px; height: 48px; }
</style>
