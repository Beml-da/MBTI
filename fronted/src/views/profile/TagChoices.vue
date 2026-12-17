<script setup lang="ts">
import HomeIcon from '@/components/home/HomeIcon.vue'
defineProps<{ label: string; options: string[]; limit: number }>()
const selected = defineModel<string[]>({ required: true })
function toggle(option: string) {
  selected.value = selected.value.includes(option)
    ? selected.value.filter(item => item !== option) : [...selected.value, option]
}
</script>

<template>
  <fieldset class="tag-choices">
    <legend>{{ label }} <span>已选 {{ selected.length }} / {{ limit }}</span></legend>
    <div class="personal-tags">
      <button v-for="option in options" :key="option" type="button"
        :aria-pressed="selected.includes(option)" :disabled="!selected.includes(option) && selected.length >= limit"
        @click="toggle(option)">
        <HomeIcon v-if="selected.includes(option)" name="check"/>{{ option }}
      </button>
    </div>
  </fieldset>
</template>
