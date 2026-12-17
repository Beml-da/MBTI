<template>
  <svg class="infj-art" viewBox="0 0 240 192" xmlns="http://www.w3.org/2000/svg" aria-hidden="true" focusable="false">
    <ellipse cx="120" cy="166" rx="76" ry="13" fill="var(--color-mint, #42866d)" opacity=".14"/>
    <ellipse cx="119" cy="166" rx="49" ry="7" fill="#193f35" opacity=".14"/>
    <path d="M38 157l10-10 8 8 10 2m113 1 10-6 11 5" fill="none" stroke="#4c8b71" stroke-opacity=".55" stroke-width="1.5" stroke-linecap="round"/>
    <circle cx="120" cy="94" r="68" fill="none" stroke="#65a587" stroke-opacity=".33" stroke-dasharray="3 6"/>
    <circle cx="56" cy="72" r="3" fill="#70ad91"/>
    <circle cx="181" cy="126" r="2.5" fill="#70ad91"/>
    <path d="M54 102v12m-6-6h12m133-35v8m-4-4h8" fill="none" stroke="#86bca3" stroke-width="2" stroke-linecap="round"/>
    <g class="infj-body" stroke-linejoin="round">
      <!-- Boots, robe and sleeves. -->
      <path d="M96 142l17 1-3 17-14 3-10-3 2-6 7-2zm31 2 15-3 3 13 8 2v5l-17 3-9-5z" fill="#214b46"/>
      <path d="m102 88 32-5 9 26 12 38-29 7-39-7 10-33z" fill="#4f8c68"/>
      <path d="m105 91 17 5-5 21-11 33-19-3 10-33z" fill="#79a971"/>
      <path d="m129 93 9-1 17 55-29 7-9-3 15-18z" fill="#3c7158"/>
      <path d="m92 143 15 6 19 2 25-6 4 2-29 7-39-7z" fill="#9cbc7e" opacity=".78"/>
      <path d="m93 110 31 8 20-6 2 6-22 7-32-9z" fill="#254c44"/>
      <path d="m120 116 6 2-1 6-6-1z" fill="#dfcb82"/>
      <path d="m103 86-15 7-13 26 10 7 17-16 8-15z" fill="#588d64"/>
      <path d="m89 96-13 23 8 3 16-17z" fill="#88ad72"/>
      <path d="m75 117 11 7-4 6-10-1-2-5z" fill="#d8a685"/>
      <path d="m129 86 15 4 12 14 13-8 7 8-17 15-11-2-17-16z" fill="#396f56"/>
      <path d="m143 92 14 12 11-7 4 6-14 11-11-5z" fill="#6ba078"/>
      <!-- Hair, face and beard. -->
      <path d="m96 48 15-12 18 3 13 12-2 30-37 8-13-11z" fill="#bac9bd"/>
      <path d="m95 48 14-10 9 4-13 13-8 21-7 2z" fill="#e5e9d8"/>
      <path d="m108 51 11-6 14 7 6 13-3 16-16 11-16-9-4-17z" fill="#e9bb93"/>
      <path d="m130 51 9 14-3 16-11 9-1-16 5-7z" fill="#ca9375"/>
      <path d="m102 68-5-2-1 7 7 6zm35 0 5-2v7l-5 4z" fill="#d8a280"/>
      <path d="m101 78 12-4 8 5 8-3 10 2-5 13-11 18-16-11z" fill="#e3eadb"/>
      <path d="m122 81 8-5 9 2-5 13-11 18 3-15z" fill="#b3c5b7"/>
      <path d="m102 78 11-4 8 5-13 3-7 4zm19 1 9-3 9 2-1 5-10-2z" fill="#f4f1df"/>
      <path d="m111 60 5-2 3 2m6 0 5-1 3 2" fill="none" stroke="#83978b" stroke-width="1.7" stroke-linecap="round"/>
      <path class="infj-eyes" d="M113 65h1m14 0h1" fill="none" stroke="#30413c" stroke-width="2.8" stroke-linecap="round"/>
      <path d="m122 65-2 8 4 1" fill="none" stroke="#b47e60" stroke-width="1.5" stroke-linecap="round"/>
      <path d="m100 85 4 10-7-2-4-8zm36 0 6 3-4 9-5-4z" fill="#a3bf81"/>
      <!-- Staff rises from the hand; its crystal lights independently. -->
      <path d="M156 149l24-91" fill="none" stroke="#255849" stroke-width="4" stroke-linecap="round"/>
      <path d="m176 69 4-11 6-4-2 10-5 6z" fill="#d9c586"/>
      <path d="m170 95 5-2 5 4-3 8-6 1-4-5z" fill="#e0ae88"/>
      <g class="infj-light">
        <circle cx="184" cy="52" r="15" fill="#a8e6bd" opacity=".35"/>
        <path d="m184 42 6 9-7 11-5-9z" fill="#9bdbac" stroke="#4d8e70" stroke-width="1.5"/>
        <path d="m184 44-1 13 5-6z" fill="#dcf7d7"/>
        <path d="M195 35v9m-4.5-4.5h9m-24 0v5m-2.5-2.5h5" fill="none" stroke="#9cdbb1" stroke-width="1.7" stroke-linecap="round"/>
      </g>
      <path d="m110 101 4 4-4 4-4-4z" fill="#e9d78c"/>
    </g>
  </svg>
</template>

<style scoped>
.infj-art { display: block; width: 100%; height: auto; }
.infj-body { animation: infj-breathe 2.35s ease-in-out 2; transform-origin: 119px 162px; }
.infj-eyes { transform-origin: 121px 65px; animation: infj-blink 4.7s linear 1; }
.infj-light { transform-origin: 183px 53px; animation: infj-glow 2.35s ease-in-out 2; }
@keyframes infj-breathe { 0%, 100% { transform: none; } 50% { transform: translateY(-2px) rotate(-1.3deg); } }
@keyframes infj-blink { 0%, 39%, 44%, 100% { transform: scaleY(1); } 41% { transform: scaleY(.12); } }
@keyframes infj-glow { 0%, 100% { transform: none; opacity: 1; } 50% { transform: scale(1.12); opacity: .72; } }
@media (prefers-reduced-motion: reduce) {
  .infj-body, .infj-eyes, .infj-light { animation: none; }
}
</style>
