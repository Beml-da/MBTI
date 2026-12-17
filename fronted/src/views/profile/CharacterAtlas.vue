<script setup lang="ts">
import { computed, ref } from 'vue'
import { mbtiLabel, personalities } from '@/mbti'
import HomeIcon from '@/components/home/HomeIcon.vue'
import CharacterArt from '@/components/characters/CharacterArt.vue'
import CharacterDialog from '@/components/characters/CharacterDialog.vue'
import { groups, stories, type Group } from '@/components/characters/residents'
import type { HomeState } from '@/views/home/home'

const props = defineProps<{ home: HomeState }>()
const preview = ref<InstanceType<typeof CharacterDialog>>()
const filter = ref<Group | 'all'>('all')
const mine = computed(() => personalities.find(person => person.code === props.home.planet.current?.type))
const visible = computed(() => personalities.filter(person => filter.value === 'all' || filter.value === person.group))
</script>

<template>
  <section class="atlas" aria-label="人格图鉴">
    <RouterLink class="outline-action atlas-back" :to="{ name: 'my-planet' }">
      <HomeIcon name="back"/>返回个人资料
    </RouterLink>
    <div class="atlas-bar">
      <div class="atlas-filters" role="group" aria-label="按人格分组筛选">
        <button type="button" :aria-pressed="filter === 'all'" @click="filter = 'all'">全部 <span>{{ personalities.length }}</span></button>
        <button v-for="(name, key) in groups" :key="key" type="button" :data-mbti="key"
          :aria-pressed="filter === key" @click="filter = key">
          <i aria-hidden="true"></i>{{ name }}<span>{{ key }}</span>
        </button>
      </div>
      <button v-if="mine" type="button" class="atlas-mine" aria-haspopup="dialog" @click="preview?.open(mine)">
        <HomeIcon name="sparkle"/>我的形象<HomeIcon name="right"/>
      </button>
    </div>

    <div class="atlas-grid">
      <button v-for="(person, index) in visible" :key="person.code" type="button" class="atlas-entry"
        :style="{ '--motion-delay': index * -1.27 + 's' }"
        :data-mbti="person.group" aria-haspopup="dialog" @click="preview?.open(person, visible)">
        <span v-if="person === mine" class="own-mark"><HomeIcon name="sparkle"/>我</span>
        <span class="portrait"><CharacterArt :person="person"/></span>
        <strong>{{ mbtiLabel(person.code) }}</strong>
        <span class="caption">{{ stories[person.code].title }}</span>
      </button>
    </div>
    <CharacterDialog ref="preview"/>
  </section>
</template>

<style scoped>
.atlas-bar, .atlas-filters, .atlas-bar button, .own-mark { display: flex; align-items: center; }
.atlas .atlas-back { display: inline-flex; margin-bottom: 12px; }
.atlas-bar { justify-content: space-between; margin-bottom: 21px; gap: 12px; flex-wrap: wrap; }
.atlas-filters { flex-wrap: wrap; gap: 8px; }
.atlas-bar button {
  gap: 7px; justify-content: center; font-weight: 500; font-size: 14px; color: var(--color-body);
  border: 1px solid var(--color-border-soft); padding: 8px 16px; border-radius: 99px; background: var(--color-card);
}
.atlas-filters button { --filter: var(--mbti-ink, var(--primary-ink)); }
.atlas-filters button span { font-size: 12px; font-weight: 600; opacity: .85; }
.atlas-filters i { width: 7px; height: 7px; border-radius: 50%; background: var(--filter); }
.atlas-filters button[aria-pressed="true"], .atlas-filters button:hover {
  color: var(--filter); background: var(--mbti-tint, var(--color-surface-tint));
  border-color: color-mix(in srgb, var(--filter) 35%, transparent);
}
.atlas-bar .atlas-mine { color: var(--primary-ink); font-size: 13px; border: none; background: none; padding: 8px 0; }
.atlas-mine:hover { color: var(--color-title); }
.atlas-mine .icon { width: 15px; height: 15px; }
.atlas-mine .icon:first-child, .own-mark .icon { fill: currentColor; stroke: none; }
.atlas-grid { display: grid; grid-template-columns: repeat(4,minmax(0,1fr)); gap: clamp(12px,1.35vw,20px); }
.atlas-grid .atlas-entry {
  display: flex; flex-direction: column; align-items: center; position: relative;
  background: radial-gradient(ellipse 71% 61% at 50% 40%, var(--mbti-tint), transparent), var(--color-card);
  border-radius: var(--curve); border: 1px solid var(--color-border-soft); box-shadow: var(--shadow-card);
  padding: 5px 0 20px; color: var(--mbti-ink);
}
.atlas-grid .atlas-entry:is(:hover,:focus-visible) {
  border-color: color-mix(in srgb, var(--mbti-ink) 52%, transparent);
  transform: translateY(-3px);
}
.portrait { width: min(100%, 264px); display: block; }
.atlas-entry strong { font-size: clamp(16px,1.3vw,20px); letter-spacing: .02em; }
.caption { margin-top: 3px; color: var(--color-body); font-size: 13px; letter-spacing: .08em; }
.own-mark {
  position: absolute; top: 12px; left: 12px; gap: 3px; padding: 2px 7px;
  background: var(--mbti-tint); border-radius: 12px; font-size: 11px; font-weight: 600;
}
.own-mark .icon { width: 12px; height: 12px; }
@media (max-width: 850px) {
  .atlas-filters button { font-size: 13px; padding: 7px 11px; }
  .atlas-bar .atlas-mine { display: none; }
}
@media (max-width: 740px) {
  .atlas-grid { grid-template-columns: repeat(2, minmax(0,1fr)); }
  .atlas-entry strong { font-size: 15px; }
  .atlas-grid .atlas-entry { border-radius: 16px; padding-bottom: 15px; }
  .atlas-filters { width: 100%; justify-content: space-between; gap: 4px; }
  .atlas-filters button { padding: 7px 0; flex: 1; gap: 4px; }
  .atlas-filters button span { display: none; }
  .own-mark { top: 6px; left: 6px; }
  .caption { font-size: 12px; }
}
@media (max-width: 395px) {
  .atlas-filters button { font-size: 12px; }
  .atlas-filters i, .own-mark .icon { display: none; }
  .atlas-entry strong { font-size: 14px; }
}
@media (max-width: 365px) {
  :global(body:has(.atlas)) { min-width: 0; }
  :global(.home-stage:has(.atlas) .theme-toggle > span:first-of-type) { display: none; }
}
</style>
