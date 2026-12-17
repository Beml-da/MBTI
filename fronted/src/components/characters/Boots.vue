<script setup lang="ts">
defineProps<{ wide?: boolean }>()
</script>

<template>
  <g v-if="wide">
    <path fill="var(--deep)" d="M99 115h38l13 38 10 6-1 5-24-1-16-29-15 28-25 2 1-7 11-6Z"/>
    <path fill="var(--shade)" d="M99 115h38l9 30-15 2-12-13-9 13-17-3Z"/>
    <path fill="var(--mid)" d="m100 116 16 7-21 22Z"/>
    <path fill="var(--light)" d="m91 149 16 3-2 4-15-4zm43 2 13-3 1 3-13 4Z"/>
  </g>
  <g v-else>
    <path fill="var(--deep)" d="m98 114 41 2 3 37 12 5v6h-24l-10-36-9 35-24 1-1-6 10-5Z"/>
    <path fill="var(--shade)" d="m98 114 41 2 2 30-15 1-6-19-6 20-18-3Z"/>
    <path fill="var(--mid)" d="m101 116 15 7-14 23Z"/>
    <path fill="var(--light)" d="m96 149 17 2-1 3-16-2zm31 1 14-2 1 3-14 3Z"/>
  </g>
</template>
