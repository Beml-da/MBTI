<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watchEffect } from 'vue'
import PlanetMarkings from './PlanetMarkings.vue'

const props = defineProps<{ animated: boolean }>()
const motion = window.matchMedia('(prefers-reduced-motion: reduce)')
const reduced = ref(motion.matches)
const elapsed = ref<number | null>(null)
const turn = 2 * Math.PI
const tilt = 23 * Math.PI / 180
const projection = 0.36
const ringPeriod = 20_000
const ringFront = 'M141 229c14 20 92 6 164-24 82-35 146-79 137-100'

function syncMotion() {
  reduced.value = motion.matches
}

onMounted(() => {
  motion.addEventListener('change', syncMotion)
  watchEffect(onCleanup => {
    if (!props.animated || reduced.value) {
      elapsed.value = null
      return
    }
    const start = performance.now()
    let frame: number
    function draw(time: number) {
      elapsed.value = Math.max(0, time - start)
      frame = requestAnimationFrame(draw)
    }
    draw(start)
    onCleanup(() => cancelAnimationFrame(frame))
  })
})

onUnmounted(() => motion.removeEventListener('change', syncMotion))

// Recover the orbital phase from the original illustration's positions.
function orbit(id: string, x: number, y: number) {
  const u = (x - 291) * Math.cos(tilt) - (y - 167) * Math.sin(tilt)
  const v = ((x - 291) * Math.sin(tilt) + (y - 167) * Math.cos(tilt)) / projection
  const radius = Math.hypot(u, v)
  const phase = Math.atan2(v, u)
  const period = ringPeriod * (radius / 162) ** 1.5
  return (time: number | null) => {
    if (time === null) return { id, depth: 0, transform: `translate(${x} ${y})` }
    const angle = phase - turn * (time % period) / period
    const depth = Math.sin(angle)
    const along = radius * Math.cos(angle)
    const across = radius * projection * depth
    const cx = 291 + along * Math.cos(tilt) + across * Math.sin(tilt)
    const cy = 167 - along * Math.sin(tilt) + across * Math.cos(tilt)
    return { id, depth, transform: `translate(${cx} ${cy}) scale(${1 + 0.1 * depth})` }
  }
}

const orbits = [orbit('peach-orb', 107, 239), orbit('mint-orb', 463, 112)]
const moons = computed(() => orbits.map(position => position(elapsed.value)).sort((a, b) => a.depth - b.depth))
const ringOffset = computed(() => -704 * ((elapsed.value ?? 0) % ringPeriod) / ringPeriod)
// Let the orbital plane precess gently around the fixed light source.
const precession = computed(() => elapsed.value === null ? undefined
  : `rotate(${3.5 * Math.sin(turn * elapsed.value / 36000)} 291 167)`)

// Each stripe narrows at the limb as the mint moon spins.
const mintStripes = computed(() => {
  const angle = ((elapsed.value ?? 0) % 8000) * Math.PI / 8000
  return [-9, 4.5].map(y => {
    const width = Math.sqrt(14 ** 2 - y ** 2)
    const x = (a: number) => width * Math.sin(Math.max(-Math.PI / 2, Math.min(Math.PI / 2, a)))
    return [angle, angle - Math.PI].map(a => {
      const start = x(a - 0.51)
      const end = x(a + 0.62)
      return start < end ? `M${start} ${y} H${end}` : ''
    }).join('')
  }).join('')
})
</script>

<template>
  <g>
    <defs>
      <g id="peach-orb" class="small-planet peach-orb">
        <circle r="21" fill="url(#peach-planet)"/>
        <g transform="rotate(-22)" fill="none" stroke-width="3">
          <ellipse rx="31" ry="8" stroke="#e9cfbd"/>
          <ellipse v-if="elapsed !== null" rx="31" ry="8" pathLength="134" stroke="#fff2de"
            stroke-dasharray="19 33 7 75" :stroke-dashoffset="134 * (elapsed % 12000) / 12000" stroke-linecap="round"/>
        </g>
      </g>
      <clipPath id="mint-surface"><circle r="14"/></clipPath>
      <g id="mint-orb" class="small-planet mint-orb">
        <circle r="14" fill="url(#mint-planet)"/>
        <g stroke="#c9e8db" stroke-width="3" stroke-linecap="round" opacity=".6">
          <path v-if="elapsed === null" d="M-9 -6l12-5m-6 17 11-4"/>
          <path v-else :d="mintStripes" transform="rotate(-23)" clip-path="url(#mint-surface)"/>
        </g>
      </g>
      <!-- A continuous track joins the painted foreground arc to the far side. -->
      <path id="ring-track" :d="ringFront + ' A163 52 -23 0 0 141 229Z'" pathLength="704"/>
      <clipPath id="ring-visible">
        <path clip-rule="evenodd" transform="translate(291 167) rotate(-23)"
          d="M-180 -75H180V75H-180Z M-92 0A92 92 0 0 1 92 0Z"/>
      </clipPath>
    </defs>

    <g :transform="precession">
      <use v-for="moon in moons.filter(m => m.depth < 0)" :key="moon.id" :href="'#' + moon.id" :transform="moon.transform"/>
      <ellipse cx="290" cy="169" rx="162" ry="52" fill="none" stroke="var(--ring-back)" stroke-width="11" transform="rotate(-23 290 169)"/>
    </g>
    <circle cx="291" cy="167" r="92" fill="url(#planet-surface)"/>
    <g :transform="precession">
      <PlanetMarkings :elapsed="elapsed" />
      <path :d="ringFront" fill="none" stroke="url(#ring-gradient)" stroke-width="12" stroke-linecap="round"/>
      <path d="M143 228c27 16 95-1 163-29 66-29 122-61 134-85" fill="none" stroke="#fff" stroke-opacity=".55" stroke-width="2" stroke-linecap="round"/>
      <g v-if="elapsed !== null" clip-path="url(#ring-visible)" fill="none" stroke-linecap="round" :stroke-dashoffset="ringOffset">
        <use href="#ring-track" stroke="var(--ring-highlight)" stroke-width="8" opacity=".45" stroke-dasharray="56 120 20 106 77 85 42 198"/>
        <use href="#ring-track" stroke="#fff" stroke-width="2.5" opacity=".72" stroke-dasharray="21 148 7 148 35 126 14 205"/>
      </g>
      <use v-for="moon in moons.filter(m => m.depth >= 0)" :key="moon.id" :href="'#' + moon.id" :transform="moon.transform"/>
    </g>
  </g>
</template>
