<script setup lang="ts">
import Boots from './Boots.vue'
import ResidentFace from './ResidentFace.vue'
import type { Code } from './residents'

defineProps<{ code: Code }>()
</script>

<template>
  <g v-if="code==='ISTP'">
    <Boots wide/>
    <path fill="#e1a12d" d="m94 88 20-5 29 5-6 21 6 16-45 5-1-25Z"/>
    <path fill="#ffdb6c" d="m94 88 20-5 5 43-21 4-1-25Z"/>
    <path fill="#72604b" d="m104 85 6-1 3 15 14-1 4-13 6 1-4 19 5 16-37 3 7-20Z"/>
    <path fill="#998269" d="m110 104 19-1-2 9-14 1Z"/>
    <path fill="#4e433b" d="m96 117 44-2 2 9-45 3Z"/>
    <path fill="#d38b3e" d="m100 120 13-1-1 13-13 1zm25-2 13-1 2 13-14 1Z"/>
    <path fill="#d78c2f" d="m96 88-10 4-13 18 15 16 10-8-9-9 12-9zm46 0 12 12 13-5 6 11-21 10-14-15Z"/>
    <path fill="#f6c557" d="m86 92 10-4-23 22 10 2zm56-4 12 12-2 6-11-10Z"/>
    <path fill="#664f3e" d="m84 121 9-7 10 5-5 10-7 1Z"/>
    <ResidentFace :code="code"/>
    <g class="swing">
      <path fill="#93a7ac" d="m154 125 12-44-8-9 4-13 7-3-2 11 6 4 6-4 2-9 6 10-5 11-9 4-10 46Z"/>
      <path fill="#d1e1df" d="m154 125 12-44-8-9 4-13 7-3-6 16 7 8-11 48Z"/>
      <path fill="#536369" d="m162 115 5-21 3 1-5 21Z"/>
    </g>
    <path fill="#7d5334" d="m156 98 9-5 9 6-3 9-12 1Z"/>
    <path class="glint" d="M153 49v10m-5-5h10m22-14v6m-3-3h6" stroke="#f1bb47" stroke-width="2"/>
  </g>

  <g v-else-if="code==='ISFP'">
    <Boots/>
    <path fill="#f3b43e" d="m96 88 15-5 31 6-7 23 21 29-34 6-41-8 21-27Z"/>
    <path fill="#da8132" d="m121 98 21-9-7 23 21 29-34 6Z"/>
    <path fill="#ffedba" d="m106 86 5-1 4 13 11-1 6-12 5 3-5 23 11 23-26 7-23-6 15-23Z"/>
    <path fill="#ae4e3a" d="m100 85 14-2 9 8 16-6-17 13-18-6-25-3 7-9Z"/>
    <path fill="#f7cb68" d="m97 88-14 6-9 17 22 14 6-12-13-6 13-7zm44 1 10 13 10-7 8 10-19 14-15-18Z"/>
    <path fill="#cf7933" d="m74 111 22 14 2-7-13-9zm76 8 19-14-4-6-15 13-10-13Z"/>
    <ResidentFace :code="code" transform="rotate(-6 120 85)"/>
    <path fill="#9d6134" d="m80 125 10-17 22-6 21 6 4 12-10 14-24 5Z"/>
    <path fill="#e7b478" d="m80 122 10-17 22-6 21 6 4 12-10 14-24 5Z"/>
    <circle cx="92" cy="117" r="5" fill="#885735"/>
    <circle cx="102" cy="109" r="4.5" fill="#e45947"/><circle cx="116" cy="108" r="4.5" fill="#fff09e"/>
    <circle cx="126" cy="116" r="5" fill="#5f9fc4"/><circle cx="112" cy="125" r="4.5" fill="#598e62"/>
    <path fill="#f1bc91" d="m80 121 9-5 9 4-7 10-8-1Z"/>
    <g class="swing">
      <path stroke="#865339" stroke-width="4" d="m154 120 18-54"/>
      <path fill="#aac0ba" d="m166 69 8-6 1 10-6 7-6-2Z"/>
      <path fill="#cd5b40" d="m166 68 2-13 12-10 2 13-8 12Z"/>
      <path fill="#f49b5c" d="m166 68 2-13 12-10-5 13Z"/>
    </g>
    <path fill="#edb284" d="m154 99 5-7 10 2 1 9-9 4Z"/>
    <g class="rise" fill="#ef8c59"><circle cx="161" cy="46" r="3"/><circle cx="172" cy="35" r="2"/></g>
  </g>

  <g v-else-if="code==='ESTP'">
    <Boots wide/>
    <path fill="#fff0c3" d="m98 85 20-3 23 6-6 29-36 5Z"/>
    <path fill="#844b32" d="m98 85 9-2 12 34-13 15-21-4 15-23Zm31-3 14 6-2 19 8 16-13 5-13-14Z"/>
    <path fill="#dc8b2e" d="m98 85 9-2 12 34-18-14 4-7-9-1Zm31-3 14 6-13 9 5 5-12 12Z"/>
    <path fill="#f4c44f" d="m79 72 24 8 33 3-9 12-21-3-22-9-23 7Z"/>
    <path fill="#ad6034" d="m99 87-12 2-24 20 7 9 32-18zm43 0 13 12 16-17 9 7-23 27-19-13Z"/>
    <path fill="#d89749" d="m87 89-24 20 7 1 25-19zm55-2 13 12 16-17 3 4-18 20Z"/>
    <path fill="#eab386" d="m62 108-10 7 3 7 9 1 6-7zm108-24-4-9 5-4 5 5 8-5-1 9-6 8Z"/>
    <ResidentFace :code="code" transform="rotate(5 120 87)"/>
    <g class="float">
      <path fill="#ffefc6" d="m148 48 55-11-28 34-6-12Z"/>
      <path fill="#b6a582" d="m148 48 55-11-34 22Z"/>
      <path fill="#ddaf4c" d="m169 59-7 12 1-16 40-18Z"/>
      <path d="M150 63h6m-10 5h8" stroke="#efc667" stroke-width="2"/>
    </g>
  </g>

  <g v-else>
    <Boots wide/>
    <path fill="#c15247" d="m95 88 22-6 22 5-7 21 29 19-30 14-52-12 23-20Z"/>
    <path fill="#e79131" d="m95 88 22-6 6 28 8 31-52-12 23-20Z"/>
    <path fill="#ffcf5c" d="m103 110 10 2-11 22-23-5Zm20 0 9-2 17 24-18 9Z"/>
    <path fill="#ffecaa" d="m96 86 11-1 16 12 12-13 6 4-18 17Z"/>
    <path fill="#743843" d="m101 107 31-2 4 6-36 3Z"/>
    <path fill="#ffdd78" d="m112 110 8-7 6 5-6 8Z"/>
    <path fill="#efae36" d="m97 88-24 5-11-17-10 7 12 26 37-6zm40-2 10 2 14 21-9 8-17-16Z"/>
    <path fill="#e9ad81" d="m54 84-8-9 4-6 4 1v-8l5-1 3 16zm93 14-2-7 8-3 10 10-9 8Z"/>
    <ResidentFace :code="code" transform="rotate(7 120 85)"/>
    <path stroke="#584254" stroke-width="6" d="m140 82 19 22"/>
    <path stroke="#f5d774" stroke-width="3" d="m143 92 7-6"/>
    <path fill="#4b435a" d="m132 75 6-5 9 2 3 9-7 7-9-2Z"/>
    <path fill="#9682a0" d="m132 75 6-5 9 2-6 9-7 5Z"/>
    <path fill="#f0bb88" d="m145 95 8-6 5 4-5 9-5-1Z"/>
    <g class="rise" fill="#ebb94b">
      <path d="m161 53 23-7v22h-4V53l-15 5v17h-4Z"/>
      <ellipse cx="159" cy="75" rx="6" ry="4"/><ellipse cx="178" cy="68" rx="6" ry="4"/>
    </g>
    <path class="glint" stroke="#e6986e" d="M68 40v12m-6-6h12m1 12v6m-3-3h6" stroke-width="2"/>
  </g>
</template>
