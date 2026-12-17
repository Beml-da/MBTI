<script setup lang="ts">
import type { Code } from './residents'
defineProps<{ code: Code }>()
</script>

<template>
  <g>
    <!-- Long hair, ponytails and hoods sit behind the face. -->
    <path v-if="code==='INTP'" fill="#553f73" d="m103 58-17-7-8 10 5 17-9 10 24-4 7-14Z"/>
    <path v-if="code==='ENTJ'" fill="#382f49" d="m100 48 34-7 13 14 6 30 13 9-32 5-26-4-24-7 11-13Z"/>
    <path v-if="code==='INFP'" fill="#c3ae55" d="m96 54 20-19 27 14 4 44 10 18-28-11-34 6-15-13 11-9Z"/>
    <path v-if="code==='ENFP'" fill="#186552" d="m111 52-22-7-15 12 7 13-14 10 25 4 15-9Z"/>
    <path v-if="code==='ISFJ'" fill="#785240" d="m99 46 28-12 15 11 6 38-20 11-35-5-3-12Z"/>
    <path v-if="code==='ESFJ'" fill="#833f32" d="m110 49-28-8-11 17 15 12 14-2Z"/>
    <path v-if="code==='ISFP'" fill="#84452e" d="m97 50 17-9 29 3 4 39-12 11-8-15-27 9-11-10Z"/>
    <path v-if="code==='ESFP'" fill="#643244" d="m96 55-14-17 4-15 23-6 13 20 19 2 12 36-12 22-42-3-13-14Z"/>
    <path fill="#d79775" d="m112 76 16 1 1 16-10 6-9-9Z"/>
    <path fill="#edb68e" d="m100 61-5-1-1 9 8 5zm38 0 7-1-1 10-7 4Z"/>
    <path fill="#f0bf94" d="m99 52 19-12 20 9 3 19-4 11-15 9-17-7-6-11Z"/>
    <path fill="#db9975" d="m131 49 7 2 3 17-4 11-15 9 11-16Z"/>
    <path fill="#f6d0a3" d="m102 55 15-10 14 4-11 11-16 4Z"/>
    <path d="m122 65-2 7 4 1" fill="none" stroke="#b37a60" stroke-width="1.45"/>
    <path v-if="['ENTJ','ESTJ','ISTP','INTJ','ISTJ'].includes(code)" d="m108 58 8 2m10 0 7-2m-16 20 9-1" fill="none" stroke="#614039" stroke-width="1.8"/>
    <g v-else>
      <path d="m108 60 5-2 4 1m9 0 4-1 4 2" fill="none" stroke="#674b40" stroke-width="1.6"/>
      <path v-if="['ESFP','ENFP','ENTP','ESTP'].includes(code)" fill="#a54a42" d="m115 76 14-1-5 6h-5Z"/>
      <path v-else d="m116 76 5 2 6-2" fill="none" stroke="#964e42" stroke-width="1.6"/>
    </g>
    <path class="eyes" d="M112 65h1m16 0h1" stroke="#34323b" stroke-width="3.1"/>

    <g v-if="code==='INTJ'">
      <path fill="#43364f" d="m99 69-6-22 14-14 19 4 13-5 6 14-9 10-16-6-14 6Z"/>
      <path fill="#816393" d="m93 47 14-14 19 4 13-5-19 15-15 4Z"/>
      <path fill="#5f435b" d="m109 78 9-4 4 1 4-1 9 3-9 1-4-1-4 2zm8 6 10-1-6 10Z"/>
    </g>
    <g v-else-if="code==='INTP'">
      <path fill="#72568d" d="m98 75-7-25 12-17 19-4 18 12 4 20-12-14 4 9-20-8-10 14 1-10Z"/>
      <path fill="#ae8acc" d="m91 50 12-17 19-4-6 13Z"/>
      <path fill="#f7c771" d="m96 46 3-2 5 8-3 2Z"/>
    </g>
    <g v-else-if="code==='ENTJ'">
      <path fill="#46384e" d="m97 72-5-24 14-16 22 1 17 12-1 22-14-21-10 8-20 4Z"/>
      <path fill="#715781" d="m92 48 14-16 22 1-16 13-13 8Z"/>
      <path fill="#ffdc86" d="m98 70 3 5-3 6-3-6Zm43 1 3 4-3 6-2-6Z"/>
    </g>
    <g v-else-if="code==='ENTP'">
      <path fill="#51385d" d="m99 67-6-13-8-8 14-1-5-14 18 7 4-12 28 12-2 23-11-13-18 7-8-6Z"/>
      <path fill="#9864a7" d="m94 31 18 7 4-12 28 12-24 6-12 5Z"/>
    </g>
    <g v-else-if="code==='INFP'">
      <path fill="#e7cf74" d="m94 76-3-25 14-16 24-3 15 16-3 15-15-15-6 9-3-8-15 12-1 23Z"/>
      <path fill="#f6e698" d="m91 51 14-16 24-3-12 13-20 16Z"/>
      <path fill="none" stroke="#659351" stroke-width="3" d="m93 44 17 5 25-6 9 5"/>
      <path fill="#fff9d6" d="m100 41 5 2 1 9-9 1-4-7zm32-4 7 3 1 7-9 2-4-6Z"/>
      <path stroke="#e3a641" stroke-width="4" d="M100 47h1m32-4h1"/>
    </g>
    <g v-else-if="code==='ENFJ'">
      <path fill="#513d36" d="m98 70-6-19 14-18 27 3 13 16-5 14-8-14-20-3-11 5zm5 4 14 6 13-1 8-6-4 12-12 6-15-7Z"/>
      <path fill="#876444" d="m92 51 14-18 27 3-23 9Z"/>
      <path fill="#efce76" d="m98 48 22 3 21-4-2 4-19 3-22-3Z"/>
    </g>
    <g v-else-if="code==='ENFP'">
      <path fill="#288665" d="m99 72-13-20 14-17 25-7 24 16-6 18-10-14-21 9 5-8-13 5Z"/>
      <path fill="#63b489" d="m86 52 14-17 25-7 24 16-26-3-14 8Z"/>
      <path fill="#fed275" d="m93 53 3-9 4 1-4 12Z"/>
    </g>
    <g v-else-if="code==='ISTJ'">
      <path fill="#84949a" d="m99 70-5-18 6-12 17-5 20 6 7 12-3 11-7-15-30 4Z"/>
      <path fill="#d9dfda" d="m94 52-4-13 17-8 30 10-21 5Z"/>
      <path fill="#8f8477" d="m111 76 11-3 10 3-4 4-6-2-7 2Z"/>
    </g>
    <g v-else-if="code==='ISFJ'">
      <path fill="#956248" d="m97 71-3-21 14-16 31 8 5 24-14-17-16 8 4-8-13 8Z"/>
      <path fill="#edf7f5" stroke="#8bbbc5" stroke-width="1.2" d="m96 34 24-7 24 7-7 13-19-3-16 3Z"/>
      <path stroke="#da726a" stroke-width="3.2" d="M116 37h8m-4-4v8"/>
    </g>
    <g v-else-if="code==='ESTJ'">
      <path fill="#374856" d="m99 66-6-19 5-13 24 3 18-5 5 13-4 19-7-15-26 3-5 5Z"/>
      <path fill="#658299" d="m93 47 5-13 24 3 18-5-12 10-24 4Z"/>
    </g>
    <g v-else-if="code==='ESFJ'">
      <path fill="#ad5740" d="m97 69-8-16 10-17 31-3 14 13-2 21-10-17-13 6-8-6-9 6Z"/>
      <path fill="#eaf5f3" stroke="#8bbbc5" stroke-width="1.3" d="m95 45-9-6 5-13 12 2 9-10 14 2 6 8 13-1 6 10-9 10-21-5Z"/>
      <path fill="#b8dce2" d="m95 45-9-6 5-13 5 11 9 5zm40-5 10-13 6 10-9 10Z"/>
      <path fill="#8ac7d2" d="m95 45 25-6 22 4-1 5-21-4-24 6Z"/>
    </g>
    <g v-else-if="code==='ISTP'">
      <path fill="#584539" d="m100 67-8-18 48-4 2 20-10-14-27 5Z"/>
      <path fill="#e5a22a" d="m91 45 7-11 13-4 15 1 12 5 6 10 9 5-45 1-19-3Z"/>
      <path fill="#ffda66" d="m93 44 8-10 12-4 1 14zm29-15 6 1 7 14h-7Z"/>
      <path fill="#a66528" d="m89 45 55 1 9 5-43-2-21 1Z"/>
    </g>
    <g v-else-if="code==='ISFP'">
      <path fill="#a65937" d="m98 76-6-24 10-12 33-3 10 18-4 11-13-19-12 10-1-7-12 10Z"/>
      <path fill="#e7a337" d="m84 42 14-14 29-1 20 12-4 8-25-3-25 10Z"/>
      <path fill="#ffd572" d="m84 42 14-14 29-1-16 11Z"/>
      <path stroke="#a06438" stroke-width="4" d="m111 29-3-6"/>
    </g>
    <g v-else-if="code==='ESTP'">
      <path fill="#734433" d="m99 64-10-19 11-2-6-14 18 8 9-12 22 12-2 27-8-15-26 5Z"/>
      <path fill="#a96135" d="m94 29 18 8 9-12 22 12-30 7Z"/>
      <path fill="#7dd3da" stroke="#624433" stroke-width="3.5" d="m99 46 16-4 4 10-14 3zm24-4 15-1-1 10-13 1Z"/>
    </g>
    <g v-else-if="code==='ESFP'">
      <path fill="#863e49" d="m96 72-4-22 11-17 25-2 18 16-4 20-9-18-6 8-7-11-17 15Z"/>
      <path fill="#bf6056" d="m92 50 11-17 25-2-11 8-13 4Z"/>
      <path fill="#ffda62" d="m94 43 4-9 5 6 8 1-8 5 1 8-7-5-7 2Zm3 28 4 6-4 5-3-5Z"/>
    </g>
    <g v-if="['ISTJ','INTP','ESTJ'].includes(code)" stroke="var(--deep)" stroke-width="1.8" fill="none">
      <path d="M98 63h6m14 1h5m14-1h5"/>
      <g v-if="code==='INTP'"><circle cx="111" cy="65" r="7.5"/><circle cx="130" cy="65" r="7.5"/></g>
      <path v-else d="M104 61h14v9h-13Zm19 0h14l-1 9h-13Z"/>
    </g>
  </g>
</template>
