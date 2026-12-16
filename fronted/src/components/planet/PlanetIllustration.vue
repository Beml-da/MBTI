<script setup lang="ts">
import PlanetSystem from './PlanetSystem.vue'

defineProps<{ animated: boolean }>()
</script>

<template>
  <svg class="planet-illustration" viewBox="0 0 580 330" role="img" aria-labelledby="planet-title">
    <title id="planet-title">柔和的紫色星球与环绕它的小小行星</title>
    <defs>
      <radialGradient id="planet-glow"><stop stop-color="var(--planet-glow)" stop-opacity=".55"/><stop offset="1" stop-color="var(--planet-glow)" stop-opacity="0"/></radialGradient>
      <radialGradient id="planet-surface" cx=".32" cy=".2" r=".85"><stop stop-color="var(--planet-highlight)"/><stop offset=".48" stop-color="var(--planet-midtone)"/><stop offset=".8" stop-color="var(--planet-shade)"/><stop offset="1" stop-color="var(--planet-deep)"/></radialGradient>
      <linearGradient id="ring-gradient" x1="0" y1="0" x2="1" y2="1"><stop stop-color="var(--ring-highlight)"/><stop offset=".5" stop-color="var(--ring-midtone)"/><stop offset="1" stop-color="var(--ring-shade)"/></linearGradient>
      <radialGradient id="peach-planet" cx=".3" cy=".25"><stop stop-color="#fff2de"/><stop offset="1" stop-color="#edc9ba"/></radialGradient>
      <radialGradient id="mint-planet" cx=".3" cy=".25"><stop stop-color="#e0f7ed"/><stop offset="1" stop-color="#9fc7bd"/></radialGradient>
      <clipPath id="planet-clip"><circle cx="291" cy="167" r="92"/></clipPath>
      <filter id="planet-shadow" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="9"/></filter>
    </defs>
    <ellipse cx="293" cy="296" rx="117" ry="12" fill="#b7acd5" opacity=".13" filter="url(#planet-shadow)"/>
    <ellipse cx="290" cy="170" rx="211" ry="155" fill="url(#planet-glow)"/>
    <ellipse cx="290" cy="169" rx="225" ry="86" fill="none" stroke="var(--orbit-line)" stroke-width="1" stroke-dasharray="3 7" transform="rotate(-23 290 169)"/>
    <PlanetSystem :animated="animated" />
    <g fill="#b8a8df"><path d="m164 64 2.5 7.5L174 74l-7.5 2.5L164 84l-2.5-7.5L154 74l7.5-2.5Z"/><path d="m414 242 2 6 6 2-6 2-2 6-2-6-6-2 6-2Z"/></g>
    <path d="m456 208 2.5 8.5 8.5 2.5-8.5 2.5-2.5 8.5-2.5-8.5-8.5-2.5 8.5-2.5Z" fill="#e8c88b"/>
    <g fill="#c5bddb"><circle cx="210" cy="281" r="3"/><circle cx="119" cy="143" r="2.5"/><circle cx="396" cy="56" r="2.5"/><circle cx="486" cy="178" r="2"/><circle cx="336" cy="282" r="2"/></g>
    <g fill="none" stroke="#d2c9e6" stroke-width="1.5"><path d="M76 178h8m-4-4v8M369 32h8m-4-4v8"/><circle cx="503" cy="251" r="4"/></g>
  </svg>
</template>
