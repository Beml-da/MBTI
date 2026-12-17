<script setup lang="ts">
import { computed } from 'vue'
import PlanetAvatar from './PlanetAvatar.vue'
import { presetAvatars, type Avatar, type Preset } from '@/api/personalInfo'

const props = defineProps<{ avatar?: Avatar }>()
const preset = computed(() => props.avatar && Object.prototype.hasOwnProperty.call(presetAvatars, props.avatar)
  ? props.avatar as Preset : undefined)
</script>

<template>
  <img v-if="avatar?.startsWith('data:image/jpeg;base64,')" class="avatar-art" :src="avatar" alt="个人头像">
  <PlanetAvatar v-else :kind="preset || 'lilac'" />
</template>

<style scoped>
img { display: block; object-fit: cover; border-radius: 50%; flex: none; }
</style>
