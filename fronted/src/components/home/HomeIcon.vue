<script setup lang="ts">
const paths = {
  atlas: 'M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14M5 9l4 1m-4 3 4 1m6-4 4-1m-4 5 4-1',
  home: 'M3 10 12 3l9 7v9a2 2 0 0 1-2 2h-4v-7H9v7H5a2 2 0 0 1-2-2Z',
  ai: 'M10 4c.9 5.8 2.2 7.1 8 8-5.8.9-7.1 2.2-8 8-.9-5.8-2.2-7.1-8-8 5.8-.9 7.1-2.2 8-8ZM19 2v6m-3-3h6M19 17v4m-2-2h4',
  chat: 'M21 11.6c0 4.8-4.1 8.5-9 8.5a10.5 10.5 0 0 1-4.5-1L3 20.5l1.3-4.6A8 8 0 0 1 3 11.6C3 6.9 7.1 3 12 3s9 3.9 9 8.6ZM8 12h.2m3.7 0h.2m3.7 0h.2',
  discover: 'M12 3a9 9 0 1 1 0 18 9 9 0 0 1 0-18Zm4 5-2.5 5.5L8 16l2.5-5.5Z',
  community: 'M12 3a9 9 0 1 1 0 18 9 9 0 0 1 0-18ZM3 12h18M12 3c-5 5-5 13 0 18 5-5 5-13 0-18Z',
  growth: 'M12 21v-7C12 6 16 4 22 4c-.3 6-2.5 10-10 10Zm0 3C5 17 2 13 2 8c6 0 10 3 10 9Z',
  settings: 'M9.5 3 10 2h4l.7 2.5 2 .9 2.4-1 2.1 3.5-1.9 2v4.2l1.9 2-2.1 3.5-2.4-1-2 .9L14 22h-4l-.7-2.5-2-.9-2.4 1-2.1-3.5 1.9-2V9.9l-1.9-2 2.1-3.5 2.4 1 2-.9Z M15.5 12a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0Z',
  logout: 'M10 4H5a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h5m-1-8h12m-5-5 5 5-5 5',
  right: 'm9 5 7 7-7 7', down: 'm5 9 7 7 7-7', back: 'm15 5-7 7 7 7',
  edit: 'M4 16 16 4c2-2 6 2 4 4L8 20l-5 1ZM14 6l4 4m-6 11h9',
  refresh: 'M3.3 10a8.8 8.8 0 0 1 15.6-3L21 10m0-6v6h-6M20.7 14a8.8 8.8 0 0 1-15.6 3L3 14m0 6v-6h6',
  check: 'm5 12 5 5L20 7', menu: 'M3 6h18M3 12h18M3 18h18',
  calendar: 'M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2Zm2-3v6m10-6v6M3 11h18',
}
defineProps<{ name: string }>()
</script>

<template>
  <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
    <path v-if="name in paths" :d="paths[name as keyof typeof paths]" />
    <use v-else :href="'#icon-' + name" />
  </svg>
</template>
