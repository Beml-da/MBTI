<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ elapsed: number | null }>()
const radius = 92
const period = 24_000
const halfPi = Math.PI / 2
const tilt = 23 * Math.PI / 180
type Point = [number, number]

// Work in the ring's coordinate system. Each latitude has its own rotation radius.
function pointOnSphere(px: number, py: number) {
  const x = (px - 291) * Math.cos(tilt) - (py - 167) * Math.sin(tilt)
  const y = (px - 291) * Math.sin(tilt) + (py - 167) * Math.cos(tilt)
  const scale = radius / Math.max(radius, Math.hypot(x, y))
  const latitudeY = y * scale
  const width = Math.sqrt(Math.max(0, radius ** 2 - latitudeY ** 2))
  const longitude = Math.atan2(x, Math.sqrt(Math.max(0, radius ** 2 - x ** 2 - y ** 2)))
  return { y: latitudeY.toFixed(2), width, longitude }
}

// Trace both edges of the original cubic Bézier bands, including their rounded ends.
function band(a: Point, b: Point, c: Point, d: Point, halfWidth: number) {
  const outer = []
  const inner = []
  const steps = 48
  for (let i = 0; i <= steps; i++) {
    const t = i / steps
    const u = 1 - t
    const coord = (k: 0 | 1) => u ** 3 * a[k] + 3 * u * u * t * b[k] + 3 * u * t * t * c[k] + t ** 3 * d[k]
    const tangent = (k: 0 | 1) => u * u * (b[k] - a[k]) + 2 * u * t * (c[k] - b[k]) + t * t * (d[k] - c[k])
    const normal = Math.atan2(tangent(1), tangent(0)) + halfPi
    const edge = (angle: number) => pointOnSphere(
      coord(0) + halfWidth * Math.cos(angle), coord(1) + halfWidth * Math.sin(angle),
    )
    if (i === 0) {
      for (let j = 1; j < 8; j++) outer.push(edge(normal + Math.PI - j * Math.PI / 8))
    }
    outer.push(edge(normal))
    inner.push(edge(normal + Math.PI))
    if (i === steps) {
      for (let j = 1; j < 8; j++) outer.push(edge(normal - j * Math.PI / 8))
    }
  }
  return outer.concat(inner.reverse())
}

function spot(cx: number, cy: number, rx: number, ry: number, halfWidth: number, degrees = 0) {
  const rotation = degrees * Math.PI / 180
  const rim = (offset: number) => Array.from({ length: 49 }, (_, i) => {
    const x = (rx + offset) * Math.cos(i * Math.PI / 24)
    const y = (ry + offset) * Math.sin(i * Math.PI / 24)
    return pointOnSphere(cx + x * Math.cos(rotation) - y * Math.sin(rotation),
      cy + x * Math.sin(rotation) + y * Math.cos(rotation))
  })
  return rim(halfWidth).concat(rim(-halfWidth).reverse())
}

function project(points: ReturnType<typeof band>, angle: number) {
  let path = ''
  for (const { y, width, longitude } of points) {
    // Clamp the far side to the horizon, keeping the surface lighting stationary.
    const visible = Math.max(-halfPi, Math.min(halfPi, longitude + angle))
    path += (path ? 'L' : 'M') + (width * Math.sin(visible)).toFixed(2) + ' ' + y
  }
  return path + 'Z'
}

const markings = [
  band([209, 113], [253, 76], [298, 95], [332, 85], 4.5),
  band([212, 123], [245, 101], [277, 111], [294, 107], 4.5),
  band([215, 219], [273, 249], [311, 200], [370, 213], 6.5),
  band([253, 244], [292, 252], [320, 236], [342, 235], 6.5),
  spot(329, 151, 17, 9, 3, -24),
  spot(254, 162, 9, 5, 2),
]

const paths = computed(() => {
  if (props.elapsed === null) return []
  // The two hemispheres carry the same markings, half a turn apart.
  const angle = (props.elapsed % (period / 2)) * Math.PI * 2 / period
  return markings.map(points => project(points, angle) + project(points, angle - Math.PI))
})
</script>

<template>
  <g clip-path="url(#planet-clip)">
    <g v-if="paths.length" transform="translate(291 167) rotate(-23)">
      <path :d="paths[0]" fill="#fff" opacity=".2"/>
      <path :d="paths[1]" fill="#fff" opacity=".2"/>
      <path :d="paths[2]" fill="#7e64b5" opacity=".15"/>
      <path :d="paths[3]" fill="#7e64b5" opacity=".15"/>
      <path :d="paths[4]" fill="#aa95dc" opacity=".25"/>
      <path :d="paths[5]" fill="#e6ddfb" opacity=".4"/>
    </g>
    <g v-else fill="none" stroke-linecap="round">
      <path d="M209 113c44-37 89-18 123-28m-120 38c33-22 65-12 82-16" stroke="#fff" stroke-opacity=".2" stroke-width="9"/>
      <path d="M215 219c58 30 96-19 155-6m-117 31c39 8 67-8 89-9" stroke="#7e64b5" stroke-opacity=".15" stroke-width="13"/>
      <ellipse cx="329" cy="151" rx="17" ry="9" stroke="#aa95dc" stroke-opacity=".25" stroke-width="6" transform="rotate(-24 329 151)"/>
      <ellipse cx="254" cy="162" rx="9" ry="5" stroke="#e6ddfb" stroke-opacity=".4" stroke-width="4"/>
    </g>
  </g>
</template>
