<script setup lang="ts">
// 固定星点，避免首页状态更新时星空跳动。
const stars = Array.from({ length: 116 }, (_, i) => ({
  x: 270 + (i * 743 % 827), y: (i * i * 17 + 5 * i + 71) % 281,
  r: .5 + (i % 6) / 6, opacity: .16 + (i * 37 % 70) / 100,
}))
</script>

<template>
  <svg class="orbit-sky" aria-hidden="true" viewBox="0 0 1100 280" preserveAspectRatio="none">
    <defs>
      <path id="sky-flare" d="M0-10Q1-1 9 0 1 1 0 10-1 1-9 0-1-1 0-10Z"/>
      <linearGradient id="comet-tail"><stop stop-color="currentColor"/><stop offset="1" stop-color="currentColor" stop-opacity="0"/></linearGradient>
    </defs>
    <g fill="currentColor">
      <circle v-for="s in stars" :key="s.x" :cx="s.x" :cy="s.y" :r="s.r" :opacity="s.opacity"/>
      <use href="#sky-flare" transform="translate(507 82) scale(.63)" />
      <use href="#sky-flare" transform="translate(945 39) scale(.72)" />
      <use href="#sky-flare" transform="translate(1054 190)" />
      <use href="#sky-flare" transform="translate(460 216) scale(.55)" />
      <use href="#sky-flare" transform="translate(673 248) scale(.46)" />
    </g>
    <g fill="none" stroke="currentColor" opacity=".16">
      <ellipse cx="809" cy="144" rx="360" ry="116" transform="rotate(-21 809 144)"/>
      <ellipse cx="809" cy="144" rx="418" ry="143" transform="rotate(-21 809 144)" opacity=".55"/>
      <path d="M272 310Q814 265 1127 8" stroke-dasharray="3 7"/>
    </g>
    <g fill="url(#comet-tail)" opacity=".8">
      <path d="M0 0 80-1 0 2Z" transform="translate(589 59) rotate(-28)"/>
      <path d="M0 0 66-1 0 1.5Z" transform="translate(967 237) rotate(-32)"/>
    </g>
    <g fill="currentColor"><circle cx="589" cy="60" r="1.9"/><circle cx="967" cy="237" r="1.6"/></g>
  </svg>
</template>
