<script setup lang="ts">
import InfjCharacter from '@/components/planet/InfjCharacter.vue'
import Analysts from './Analysts.vue'
import Diplomats from './Diplomats.vue'
import Sentinels from './Sentinels.vue'
import Explorers from './Explorers.vue'
import type { Resident } from './residents'

defineProps<{ person: Resident }>()
const figures = { NT: Analysts, NF: Diplomats, SJ: Sentinels, SP: Explorers }
</script>

<template>
  <InfjCharacter v-if="person.code === 'INFJ'" class="resident-advocate"/>
  <svg v-else class="resident" :class="person.group" viewBox="0 0 240 192" aria-hidden="true" focusable="false">
    <ellipse cx="120" cy="166" rx="76" ry="13" fill="var(--mid)" opacity=".18"/>
    <ellipse cx="119" cy="166" rx="49" ry="7" fill="var(--deep)" opacity=".18"/>
    <g fill="none" stroke="var(--mid)" stroke-linecap="round">
      <path d="M38 157l10-10 8 8 10 2m113 1 10-6 11 5" opacity=".55" stroke-width="1.5"/>
      <circle cx="120" cy="94" r="68" opacity=".38" stroke-dasharray="3 6"/>
      <path d="M54 102v12m-6-6h12m133-35v8m-4-4h8" stroke="var(--light)" stroke-width="2"/>
    </g>
    <g fill="var(--mid)"><circle cx="56" cy="72" r="3"/><circle cx="181" cy="126" r="2.5"/></g>
    <g class="resident-body" stroke-linejoin="round" stroke-linecap="round">
      <component :is="figures[person.group]" :code="person.code"/>
    </g>
  </svg>
</template>

<style>
.resident { display: block; width: 100%; height: auto; }
.resident.NT { --deep:#56416f; --shade:#6b518d; --mid:#9571bb; --light:#c6ade1; }
.resident.NF { --deep:#224f49; --shade:#3c765b; --mid:#65a587; --light:#aad080; }
.resident.SJ { --deep:#234a64; --shade:#326d90; --mid:#509ebe; --light:#89ceda; }
.resident.SP { --deep:#694836; --shade:#bc702b; --mid:#e5a231; --light:#f7ce63; }
@media (prefers-reduced-motion: no-preference) {
  .atlas .resident-advocate :is(.infj-body, .infj-eyes, .infj-light) {
    animation-iteration-count: infinite;
    animation-delay: var(--motion-delay, 0s);
  }
}
.resident .resident-body { transform-origin:119px 162px; animation: resident-breathe 2.35s ease-in-out infinite; }
.resident .eyes { transform-origin:121px 65px; animation: resident-blink 4.7s linear infinite; }
.resident :is(.glint, .swing) { transform-box:fill-box; transform-origin:center; }
.resident .glint { animation: resident-glow 2.35s ease-in-out infinite; }
.resident .swing { transform-origin:50% 100%; animation: resident-swing 3s ease-in-out infinite; }
.resident .float { animation: resident-float 3.4s ease-in-out infinite; }
.resident .rise { animation: resident-rise 2.6s ease-out infinite; }
.resident :is(.resident-body, .eyes, .glint, .swing, .float, .rise) { animation-delay: var(--motion-delay, 0s); }
@keyframes resident-breathe { 50% { transform: translateY(-2px) rotate(-1.3deg); } }
@keyframes resident-blink { 0%,39%,44%,100% { transform: scaleY(1); } 41% { transform: scaleY(.12); } }
@keyframes resident-glow { 50% { transform: scale(1.13); opacity:.7; } }
@keyframes resident-swing { 50% { transform: rotate(7deg); } }
@keyframes resident-float { 50% { transform: translate(3px,-6px); } }
@keyframes resident-rise {
  0% { transform: translateY(6px); opacity:0; }
  30%,65% { opacity:1; }
  100% { transform: translate(3px,-9px); opacity:0; }
}
@media (prefers-reduced-motion: reduce) {
  .resident g { animation:none !important; }
}
</style>
