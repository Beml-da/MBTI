<script setup lang="ts">
import Boots from './Boots.vue'
import ResidentFace from './ResidentFace.vue'
import type { Code } from './residents'

defineProps<{ code: Code }>()
</script>

<template>
  <g v-if="code==='ISTJ'">
    <Boots/>
    <path fill="#346f88" d="m94 88 20-6 25 4 3 42-46 1Z"/>
    <path fill="#599bb1" d="m94 88 20-6 6 44-24 3Z"/>
    <path fill="#e7f4ed" d="m103 85 15 4 16-4-14 28Z"/>
    <path fill="#b46550" d="m115 89 9-1-3 6 3 11-4 8-4-8 2-11Z"/>
    <path fill="#204964" d="m101 86 8-2 11 29-15-13 2-5-6-1zm30-2 8 2-2 9-5 1 2 3-14 14Z"/>
    <path fill="#6eb3c6" d="m95 88-11 5-6 34 12 3 12-30zm44-2 17 13 6 22-15 5-12-27Z"/>
    <path fill="#2d576d" d="m79 118 14 2-2 10-14-3zm16 0 47-2v5l-47 3Z"/>
    <path fill="#eeae86" d="m79 128 10 1 3 7-6 6-8-6Z"/>
    <ResidentFace :code="code"/>
    <path fill="#61514c" d="m122 101 38-10 10 39-39 9Z"/>
    <path fill="#f4f3db" d="m126 104 31-9 9 32-32 8Z"/>
    <path fill="#919d9f" d="m133 95 14-4 2 9-14 3Z"/>
    <path stroke="#6292a0" stroke-width="2" d="m142 109 13-4m-11 10 12-4m-11 11 13-4"/>
    <path fill="#ebb187" d="m157 113 7-2 5 7-3 7-8-1Z"/>
    <g class="float">
      <circle cx="168" cy="67" r="15" fill="#65b9ce" opacity=".23"/>
      <path stroke="#6cc9c5" stroke-width="4" d="m160 66 6 6 12-14" fill="none"/>
    </g>
  </g>

  <g v-else-if="code==='ISFJ'">
    <Boots/>
    <path fill="#4296b5" d="m96 88 17-5 25 3-3 22 18 36-34 5-34-7 18-33Z"/>
    <path fill="#84cdd6" d="m97 89 16-6 10 27-4 39-34-7 18-33Z"/>
    <path fill="#e6f5f5" d="m102 85 17 9 14-10-7 26 11 27-21 6-17-6 13-28Z"/>
    <path fill="#397998" d="m101 105 35 3 1 5-37-3Z"/>
    <path fill="#5ba9c9" d="m97 89-17 20-9-9-10 9 17 16 24-20zm41-3 14 7 8 30-11 2-16-22Z"/>
    <path fill="#eef5ed" d="m65 97 11 10-7 10-12-10zm78 17 16-3 3 11-14 4Z"/>
    <path fill="#eeb38f" d="m69 105-8-2-5-9 10 1 7-4 3 6Z"/>
    <ResidentFace :code="code" transform="rotate(-4 120 85)"/>
    <path stroke="#395f71" stroke-width="4" d="M140 129v-11h21v12" fill="none"/>
    <path fill="#f1f6ea" d="m128 124 42-1 2 26-44 1Z"/>
    <path fill="#a1cdd6" d="m162 123 8-2 6 5v21l-12 3Z"/>
    <path stroke="#df7470" stroke-width="5" d="M139 137h13m-6-7v14"/>
    <path fill="#efb88e" d="m145 117 10-3 5 9-7 4-9-4Z"/>
    <g class="glint">
      <path fill="#e88179" d="m70 85-12-12 2-8 8-1 4 5 6-6 7 4v7Z"/>
      <path fill="#f6aaa1" d="m70 85-12-12 2-8 8-1 4 5Z"/>
    </g>
  </g>

  <g v-else-if="code==='ESTJ'">
    <Boots wide/>
    <path fill="#284f6c" d="m93 87 23-5 28 5-5 25 6 18-19-1-7-7-6 9-24-2 9-21Z"/>
    <path fill="#4588ac" d="m93 87 19-4 7 39-30 7 9-21Z"/>
    <path fill="#e4f3f4" d="m107 83 13 6 11-6-11 29Z"/>
    <path fill="#f0bb61" d="m115 89 9-1-3 6 4 9-5 9-5-8 3-10Z"/>
    <path fill="#75b1c5" d="m102 87 6-3 12 28-16-13 4-4-7-3zm29-4 9 4-7 8 2 3-15 14Z"/>
    <path fill="#347092" d="m94 87-10 6-10 29 14 6 12-29zm49 1 12 14 10-11 9 8-16 19-22-13Z"/>
    <path fill="#cddfe4" d="m75 119 15 5-2 7-15-6zm84-22 7-9 10 7-6 10Z"/>
    <path stroke="#294659" d="m73 137 2-12 13 1 1 12" stroke-width="3" fill="none"/>
    <path fill="#4b4956" d="m62 132 40 1-1 23-41-2Z"/>
    <path fill="#756761" d="m62 132 40 1-6 11-28-2Z"/>
    <path fill="#ecc973" d="m78 141 7 1-1 6h-6Z"/>
    <path fill="#ecb48a" d="m75 123 10 2 1 6-9 2-6-5zm87-31 4-8 3-11 4 1 1 10 6 2-1 6-8 6Z"/>
    <ResidentFace :code="code"/>
    <g class="float" stroke="#67bfda" fill="#66b7cd" fill-opacity=".24" stroke-width="1.5">
      <path d="m150 52 14-5 11 6 16-5 1 19-17 5-12-6-13 5Z"/>
      <path d="M164 47v19m11-13v19" stroke-dasharray="2 3"/>
      <path d="m154 63 13-7 7 5 12-7" fill="none" stroke="#ffda87" stroke-width="2"/>
    </g>
  </g>

  <g v-else>
    <Boots/>
    <path fill="#4290ae" d="m93 89 18-6 31 5-8 20 21 29-30 9-43-7 20-32Z"/>
    <path fill="#8aceda" d="m95 91 17-8 12 28 1 35-43-7 20-32Z"/>
    <path fill="#e6f6ef" d="m105 86 5-1 6 11 10-1 6-11 5 3-5 24 12 21-23 9-26-7 12-23Z"/>
    <path fill="#548dab" d="m106 117 25-2 2 11-11 6-14-3Z"/>
    <path fill="#ed886e" d="m110 87 10 4 11-5-1 11-10-4-8 5Z"/>
    <path fill="#60acc2" d="m98 89-10 2-14 19 12 11 15-17zm42-2 11 5 11 19-14 7-12-16Z"/>
    <path fill="#d4f0ed" d="m74 110 12-4 15 10-11 11zm75-2 12 2-15 18-11-10Z"/>
    <ResidentFace :code="code" transform="rotate(4 120 85)"/>
    <path stroke="#3a6472" stroke-width="4" d="M85 117h70"/>
    <path fill="#cd8959" d="M94 98h52v17H94Z"/>
    <path fill="#f5bd91" d="M94 107h52v5H94Z"/>
    <path fill="#fff4e2" d="m94 97 9-5h35l8 5v8l-10-3-9 4-8-4-9 4-8-5-8 4Z"/>
    <path fill="#dc6158" d="m102 95-4-7 6-4 5 5-2 6zm31-1-2-6 6-3 4 5-4 5Z"/>
    <path fill="#ecb48a" d="m90 120 4-5 11 3-1 5-8 4zm43-2 10-3 6 4-5 7-10-3Z"/>
    <g class="rise" fill="none" stroke="#95c9da" stroke-width="2">
      <path d="m73 95 3-6-5-5 3-7m84 9-3-7 4-7m8 16 3-6-3-8"/>
    </g>
  </g>
</template>
