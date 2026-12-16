<template>
  <svg viewBox="0 0 226 178" preserveAspectRatio="none" aria-hidden="true" class="sidebar-art">
    <defs>
      <linearGradient id="hill-sky" x2="0" y2="1">
        <stop stop-color="#9c7dd9" stop-opacity="0"/><stop offset="1" stop-color="#9c7dd9" stop-opacity=".45"/>
      </linearGradient>
      <linearGradient id="hill-reflection" x2="0" y2="1">
        <stop stop-color="#aa94df" stop-opacity=".35"/><stop offset="1" stop-color="#745889" stop-opacity="0"/>
      </linearGradient>
      <path id="little-fir" d="M0-32-4-18h2l-5 9h3L-9 0H9L4-9h3l-5-9h2Z"/>
    </defs>
    <path fill="url(#hill-sky)" d="M0 0h226v124H0z"/>
    <circle cx="152" cy="78" r="27" fill="#c8abff" opacity=".08"/>
    <circle cx="152" cy="78" r="19" fill="#efd5f9" opacity=".7"/>
    <g fill="#bfa4e7">
      <circle v-for="n in 25" :key="n" :cx="(n*52)%226" :cy="(n*n*21+9)%87" :r=".6+(n%3)*.24" opacity=".65"/>
      <path d="m45 44 1.2 4.8L51 50l-4.8 1.2L45 56l-1.2-4.8L39 50l4.8-1.2ZM182 17l1 4 4 1-4 1-1 4-1-4-4-1 4-1Z"/>
    </g>
    <path d="m0 77 27 14 29-4 22 12 30-14 13 3 22-6 27 9 25-13 31-6v52H0Z" fill="#735e9c" opacity=".6"/>
    <path d="m0 89 21-6 18 8 31 4 40 18 23-13 25-4 35-12 13 1 20-9v48H0Z" fill="#49396d"/>
    <path d="M0 124h226v54H0z" fill="url(#hill-reflection)"/>
    <path d="M101 127h50m-39 4h26m-33 5h26m-17 6h24m-21 7h8" fill="none" stroke="#d1b7ff" opacity=".3" stroke-linecap="round"/>
    <g fill="#2a2143">
      <path d="m0 97 27 4 12 6 31 5 15 6 18 2 6 4H0ZM130 124l16-6 19-2 15-7 23-5 23-14v34Z"/>
      <use v-for="n in 23" :key="n" href="#little-fir" :transform="'translate('+(n*4-4)+' '+(104+n*.86)+') scale('+(1.2-n*.04+(n*47%17)/36)+')'"/>
      <use v-for="n in 19" :key="n" href="#little-fir" :transform="'translate('+(231-n*4)+' '+(97+n*1.46)+') scale('+(1.18-n*.055+(n*41%13)/32)+')'"/>
    </g>
    <path fill="#19162a" d="M0 108q42 27 78 28l9 4-23 4 46 19 116-35v50H0Z"/>
    <g fill="#19162a">
      <use href="#little-fir" transform="translate(11 130) scale(1.8)"/>
      <use href="#little-fir" transform="translate(32 135) scale(1.25)"/>
      <use href="#little-fir" transform="translate(198 145) scale(1.5)"/>
      <use href="#little-fir" transform="translate(220 144) scale(2.1)"/>
    </g>
  </svg>
</template>
