<script setup lang="ts">
import Boots from './Boots.vue'
import ResidentFace from './ResidentFace.vue'
import type { Code } from './residents'

defineProps<{ code: Code }>()
</script>

<template>
  <g v-if="code==='INFP'">
    <Boots/>
    <path fill="#4d926c" d="m97 88 17-7 26 9-7 20 22 30-30 10-43-11 20-29Z"/>
    <path fill="#83b371" d="m97 88 20 19 8 43-43-11 20-29Z"/>
    <path fill="#c7df8e" d="m100 111 21 1-19 32-20-5Z"/>
    <path fill="#e5edbd" d="m97 88 14-5 10 13 11-11 9 6-22 18Z"/>
    <path fill="#386f53" d="m101 108 33 1 1 6-37-1Z"/>
    <path fill="#f4ce7f" d="m113 111 6-6 5 6-5 6Z"/>
    <path fill="#669f68" d="m98 89-23 25-8 4 5 11 15-7 15-19zm41 1 12 17 14-12 7 9-20 19-17-15Z"/>
    <path fill="#94c17a" d="m75 114 23-25-12 23-14 9zm76-7 14-12 2 5-15 14-11-14Z"/>
    <path fill="#ebb189" d="m69 120-7 4 1 9 7-1 3-6zm96-22-3-6 4-4 7 6 9-3-2 6-11 6Z"/>
    <ResidentFace :code="code" transform="rotate(6 120 83)"/>
    <g class="float">
      <path fill="#ed9e88" d="m172 73-8-13-9-3 3 13 10 4-9 3 4 8 9-8 9 6 4-9-7-3 8-11-8 1Z"/>
      <path class="glint" fill="#ffde87" d="m171 74-11-11 3 7zm1 1 11-11-4 7-5 6Z"/>
      <path d="m169 68 4 11" stroke="#855443" stroke-width="2"/>
    </g>
    <g class="swing">
      <path d="m69 144-7-35" stroke="#478560" stroke-width="2"/>
      <path fill="#97c17e" d="m64 117 5-10 7-1-4 7Z"/>
      <path fill="#fff3b5" d="m63 112-7-1-4-7 5-4 1-6 6 3 5-2 3 6-3 6Z"/>
      <circle fill="#e9aa4e" cx="62" cy="104" r="4"/>
    </g>
  </g>

  <g v-else-if="code==='ENFJ'">
    <Boots wide/>
    <path fill="#33755d" d="m97 85-25 41-15 12 37-4 44-11 27 14-15-45-16-10Z"/>
    <path fill="#7eb376" d="m97 85-25 41-15 12 31-14Z"/>
    <path fill="#94bda4" d="m93 87 23-6 28 6-8 27 8 19-26 3-22-6 4-19Z"/>
    <path fill="#578973" d="m120 109 24-22-8 27 8 19-26 3Z"/>
    <path fill="#2b6258" d="m99 110 38 2 1 6-39-2Z"/>
    <path fill="#6fa16c" d="m92 85 10 13-17 26-9-6zm52 1 14 16-3 15-13-5-8-13Z"/>
    <path fill="#3c7852" d="m82 89 11-9 28 13 22-12 12 13-17-1-18 12-21-11-17 4Z"/>
    <path fill="#f1d079" d="m113 97 7-6 6 6-6 7Zm2 17 5-6 5 6-5 6Z"/>
    <ResidentFace :code="code"/>
    <path stroke="#324842" stroke-width="4" d="m74 111 7 13"/>
    <path fill="#dfebe7" d="m71 108-12-4-16-44 13 5 17 30Z"/>
    <path fill="#87aeaf" d="m71 108-28-48 13 5 17 30Z"/>
    <path d="m59 111 22-11" stroke="#ebc674" stroke-width="5"/>
    <path fill="#ebb389" d="m73 109 7-2 5 7-5 6-8-4Z"/>
    <path fill="#e6c679" d="m130 108 21-12 22 11-5 26-17 12-17-14Z"/>
    <path fill="#326d57" d="m135 111 16-10 17 9-4 20-13 10-13-12Z"/>
    <path fill="#589676" d="M151 101v39l-13-12-3-17Z"/>
    <path class="glint" fill="#ffdf89" d="m151 106 3 10 10 3-10 3-3 11-3-11-10-3 10-3Z"/>
  </g>

  <g v-else>
    <Boots wide/>
    <path fill="#368869" d="m94 88 21-6 27 6-7 25 10 12-29 11-26-8 10-21Z"/>
    <path fill="#e4e9b1" d="m110 85 21-1-8 36-15-3Z"/>
    <path fill="#62b587" d="m96 87 18-5-8 37-19 13 10-29zm36-3 13 4-11 27 11 10-23 3Z"/>
    <path fill="#227257" d="m109 84-10 15 6 4-7 5 8 11 8-37zm22 0-9 44 13-20-4-6 9-8Z"/>
    <path fill="#ebbf56" d="m112 87 27-6-5 12-22 2-23-10-24 7 18-17Z"/>
    <path fill="#579c67" d="m96 90-19 21 13 15 10-6-10-9 12-10zm47-2 6 7 11-11 8 10-18 18-15-12Z"/>
    <path fill="#f2bb90" d="m88 119 11-3 5 7-9 6-5-3Z"/>
    <ResidentFace :code="code" transform="rotate(-6 120 85)"/>
    <g class="swing">
      <path fill="#32634d" d="m156 77 6 18 7-1-3-21Z"/>
      <path fill="#97cc84" d="m144 71 13-2 23-19 9 30-28-1-14 4Z"/>
      <path fill="#e6efba" d="m144 71 13-2 23-19 2 9-24 14-12 5Z"/>
      <path fill="#25604e" d="m179 50 5-3 10 33-6 2Z"/>
      <path fill="#f5ca6a" d="m145 69 7-1 4 14-7 2Z"/>
      <path class="glint" stroke="#efd478" stroke-width="2.5" d="m192 49 5-8m-1 17 11-5m-9 14 9 1"/>
    </g>
    <path fill="#e7a980" d="m155 88 6-7 9 1 1 8-8 4Z"/>
  </g>
</template>
