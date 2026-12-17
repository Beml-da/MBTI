<script setup lang="ts">
import Boots from './Boots.vue'
import ResidentFace from './ResidentFace.vue'
import type { Code } from './residents'

defineProps<{ code: Code }>()
</script>

<template>
  <g v-if="code==='INTJ'">
    <Boots/>
    <path fill="#684f83" d="m98 86 19-6 26 8-4 24 9 31-31-8-29 11 9-37Z"/>
    <path fill="#9981b8" d="m98 86 17 10 5 34-32 16 9-37Z"/>
    <path fill="#d7c4e9" d="m98 86 11-4 12 26 9-24 10 3-15 25-5 18-12-28Z"/>
    <path fill="#473859" d="m91 121 46-5 2 5-48 6Z"/>
    <path fill="#e3b56a" d="m113 117 7-1 1 7-8 1Z"/>
    <path fill="#765994" d="m98 86-13 7-7 18 15 9 7-13-7-1Zm42 1 15 21 18-7 3 9-25 12-14-14Z"/>
    <path fill="#ae91cd" d="m85 93 13-7-20 25zm55-6 15 21 10-3-13 9Z"/>
    <path fill="#efbd93" d="m166 105 4-6 4 2 9-4 1 5-9 8Z"/>
    <path fill="#eee0bf" stroke="#ab8054" stroke-width="1.6" d="m79 127 27-32 7 6-27 31Z"/>
    <path fill="#efbd93" d="m85 113 8-2 4 6-6 7-7-5Z"/>
    <ResidentFace :code="code"/>
    <g class="float" stroke="#b49cda" stroke-width="1.6">
      <path fill="#bca7e1" fill-opacity=".25" d="m150 70 15-9 15 9v17l-15 8-15-8Z"/>
      <path fill="#cbb2ec" fill-opacity=".55" d="m150 70 15 9 15-9-15-9Z"/>
      <path fill="none" d="M165 79v16m-15-8 15-9 15 9m-15-26v17" stroke-dasharray="3 3"/>
      <path d="M176 49v10m-5-5h10" stroke="#f5da94"/>
    </g>
  </g>

  <g v-else-if="code==='INTP'">
    <Boots/>
    <path fill="#776194" d="m95 88 20-7 26 5 5 53-49-3Z"/>
    <path fill="#dfd6ee" d="m96 86 15-3 9 37-7 24-28-3 12-33Zm35-3 10 3-1 23 14 30-24 3-7-26Z"/>
    <path fill="#ab92c8" d="m97 87 16 19-7 3 14 11-7-37zm34-4-8 33 13-12-5-3 8-14Z"/>
    <path fill="#f6eff8" d="m96 86-19 25 20 15 6-9-11-9 9-9zm44 0 12 14 9-11 9 5-15 23-18-13Z"/>
    <path fill="#a880c0" d="m77 111 20 15 4-5-13-12zm60-9 18 15 7-11-11 2-12-12Z"/>
    <path stroke="#754c95" d="m90 125 14 3-2 8-15-3" fill="none"/>
    <path fill="#735690" d="m98 101 27 5-4 26-26-4Z"/>
    <path fill="#cdb6df" d="m101 105 20 4-1 6-20-4Z"/>
    <path fill="#edb68e" d="m96 115 9-1 4 7-9 5-6-4Z"/>
    <ResidentFace :code="code" transform="rotate(-5 120 85)"/>
    <g class="swing">
      <path d="m151 64 14 3m-11-2-4 15-12 12 1 6 26 5 3-6-8-15 2-15" stroke="#9e8ac6" stroke-width="2" fill="#ebe2ff" fill-opacity=".66"/>
      <path fill="#9261c3" d="m147 86 15 3 4 9-2 3-23-5Z"/>
      <g class="rise" fill="#c98fe6"><circle cx="158" cy="56" r="4"/><circle cx="166" cy="45" r="2.7"/><circle cx="155" cy="37" r="1.8"/></g>
    </g>
    <path fill="#efb78b" d="m158 89 4-6 7 1 3 9-7 4Z"/>
  </g>

  <g v-else-if="code==='ENTJ'">
    <Boots wide/>
    <path fill="#513d6b" d="m100 85-21 11-17 43 41-9 43 2 15 8-14-48-21-9Z"/>
    <path fill="#806199" d="m100 85-21 11-17 43 28-31 6 19Z"/>
    <path fill="#8b64a5" d="m98 85 19-5 25 7-5 25 8 23-23-7-30 8 9-26Z"/>
    <path fill="#b391ce" d="m97 86 13-4 14 26-24-6Z"/>
    <path fill="#563965" d="m93 89-14 19 13 17 9-6-9-11 11-13zm45 1 11 16 19-5 1 11-24 6-12-13Z"/>
    <path fill="#edc67d" d="m90 94 7-10 12 1-13 10zm41-10 12 2 5 9-11-2zm-32 28 39-2v6l-40 3Z"/>
    <path stroke="#f6d57d" stroke-width="2" fill="none" d="m107 96 24 6m-24 0 23 6"/>
    <path fill="#efb98c" d="m93 119 8-5 6 4-2 6-9 2Z"/>
    <ResidentFace :code="code"/>
    <path stroke="#554269" stroke-width="3.8" d="M164 159l3-117"/>
    <g class="swing">
      <path fill="#8555a9" d="m167 44 19 6 24-3-11 13 8 15-25 1-15-8Z"/>
      <path fill="#bc89d3" d="m167 44 19 6-4 26-15-8Z"/>
      <path fill="#ffdf92" d="m183 51 3 7 8 2-8 3-3 7-2-7-7-3 7-2Z"/>
    </g>
    <path fill="#f6d07e" d="m167 33 4 7-4 6-4-6Z"/>
    <path fill="#efbb8e" d="m161 102 8-4 5 6-3 8-9-1Z"/>
  </g>

  <g v-else>
    <Boots wide/>
    <path fill="#eedff2" d="m99 87 16-5 24 3-4 35-34 3Z"/>
    <path fill="#8767b0" d="m94 87 14-4 9 38-18 16-11-6 10-23Zm35-4 14 3-4 22 14 20-10 6-22-15Z"/>
    <path fill="#563e75" d="m100 87 8-4 9 38-14-16 5-5-8-6zm29-4 11 2-10 11 4 6-13 17Z"/>
    <path fill="#e1ad59" d="m115 89 9-1-4 9 3 12-6 5-4-6 5-11Z"/>
    <path fill="#9b7dbd" d="m99 87-24 14 5 21 12-2-3-13 12-6zm43-1 14 10 9-8 7 11-16 15-18-12Z"/>
    <path fill="#674c89" d="m75 101 14 6-9 15zm63 1 18 12-1-11-15-11Z"/>
    <path fill="#efbb8e" d="m80 119 10-3 5 6-6 8-8-3zm83-27-3-7 5-2 6 3 12-3-2 6-11 8Z"/>
    <ResidentFace :code="code" transform="rotate(6 120 85)"/>
    <g class="float">
      <circle class="glint" cx="173" cy="61" r="18" fill="#fadd8a" opacity=".25"/>
      <path fill="#ffda74" d="m163 56 6-6 9 1 5 8-2 7-5 5h-7l-6-8Z"/>
      <path fill="#fff3b2" d="m163 56 6-6 3 10-3 11-6-8Z"/>
      <path stroke="#9f89c2" stroke-width="3" d="M169 73h8m-7 4h5"/>
      <path class="glint" d="m155 47 4 4m13-13v6m15 4 4-4" stroke="#ffcc73" stroke-width="2.3"/>
    </g>
  </g>
</template>
