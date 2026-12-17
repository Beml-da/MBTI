<script setup lang="ts">
import { computed, ref } from 'vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import { mbtiLabel, personalities } from '@/mbti'
import CharacterArt from './CharacterArt.vue'
import CharacterDialog from './CharacterDialog.vue'

const props = defineProps<{ code?: string | null }>()
const person = computed(() => personalities.find(item => item.code === props.code))
const preview = ref<InstanceType<typeof CharacterDialog>>()
</script>

<template>
  <div class="character-card" :data-mbti="person?.group">
    <button v-if="person" type="button" class="character-trigger" aria-haspopup="dialog" @click="preview?.open(person)">
      <span class="character-figure"><CharacterArt :person="person"/></span>
      <span class="character-copy">
        <span class="character-kicker">我的人格形象</span>
        <strong>{{ mbtiLabel(person.code) }}</strong>
        <span class="character-link">放大预览 <HomeIcon name="right"/></span>
      </span>
    </button>
    <RouterLink class="atlas-link" to="/atlas"><HomeIcon name="atlas"/>人格图鉴<HomeIcon name="right"/></RouterLink>
    <CharacterDialog ref="preview"/>
  </div>
</template>

<style scoped>
.character-card {
  display: flex; align-items: center; flex-wrap: wrap; container-type: inline-size;
  margin: 15px 0 2px; border-radius: 14px; border: 1px solid var(--color-border-soft);
  background: color-mix(in srgb, var(--mbti-tint, var(--color-surface-tint)) 52%, var(--color-surface));
}
.character-card .character-trigger {
  display: grid; grid-template-columns: minmax(64px, 108px) minmax(0, 1fr); align-items: center; flex: 1;
  gap: 9px; min-width: 0; padding: 7px 4px; border-radius: inherit; text-align: left;
}
.character-trigger:hover, .character-card .atlas-link:hover { background: var(--mbti-tint, var(--color-surface-tint)); }
.character-figure { display: block; min-width: 0; }
.character-copy { display: grid; min-width: 0; gap: 3px; }
.character-copy strong { color: var(--mbti-ink); overflow-wrap: anywhere; font-weight: 650; }
.character-kicker { color: var(--mbti-ink); font-weight: 600; font-size: 11px; letter-spacing: .08em; }
.character-link, .atlas-link { display: flex; align-items: center; gap: 4px; color: var(--color-body); font-size: 12px; }
.character-link .icon, .atlas-link .icon:last-child { width: 12px; height: 12px; }
.atlas-link { padding: 12px 10px; border-radius: 11px; color: var(--mbti-ink, var(--primary-ink)); font-weight: 500; }
.atlas-link .icon { width: 16px; height: 16px; }
@container (max-width: 325px) {
  .character-card .character-trigger { grid-template-columns: minmax(60px, 30cqi) minmax(0, 1fr); gap: 3px; }
  .atlas-link { padding-inline: 6px; }
  .atlas-link .icon:first-child { display: none; }
}
@container (max-width: 260px) {
  .atlas-link { width: 100%; justify-content: center; padding-block: 7px; }
}
</style>
