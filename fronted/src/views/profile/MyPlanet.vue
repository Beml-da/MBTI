<script setup lang="ts">
import { computed } from 'vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import OrbitSky from '@/components/home/OrbitSky.vue'
import AccountAvatar from '@/components/home/AccountAvatar.vue'
import PlanetIllustration from '@/components/planet/PlanetIllustration.vue'
import MoodScale from '@/components/home/MoodScale.vue'
import CharacterCard from '@/components/characters/CharacterCard.vue'
import { moods, type HomeState } from '@/views/home/home'
import '@/styles/personal.css'
import { mbtiLabel, mbtiGroup } from '@/mbti'

const props = defineProps<{ home: HomeState }>()
const info = computed(() => props.home.planet.details!.info)
const personality = computed(() => props.home.planet.current)
const poles: Record<string, string> = { I:'内向', E:'外向', S:'实感', N:'直觉', T:'思考', F:'情感', J:'判断', P:'知觉' }
const selected = computed(() => personality.value?.type?.split('') || [])
</script>

<template>
  <section class="home-hero personal-hero" aria-labelledby="member-name">
    <OrbitSky/>
    <div class="hero-planet"><PlanetIllustration animated/></div>
    <div class="personal-identity">
      <div class="portrait-halo"><AccountAvatar :avatar="info.avatar"/></div>
      <div class="identity-content">
        <p class="hero-kicker"><HomeIcon name="sparkle"/> MY PLANET</p>
        <div class="personal-title">
          <h1 id="member-name">{{ home.nickname }}</h1>
          <RouterLink v-if="personality?.type" class="type-choice" :data-mbti="mbtiGroup(personality.type)" to="/onboarding">
            <HomeIcon name="leaf"/>{{ mbtiLabel(personality.type) }}
          </RouterLink>
        </div>
        <p class="planet-id">星球编号 · {{ String(home.account.id).padStart(6, '0') }}</p>
        <p class="member-bio">{{ info.bio || '还没有写简介，给自己的星球留一句话吧。' }}</p>
        <div class="account-links">
          <RouterLink class="home-action" to="/profile/edit"><HomeIcon name="edit"/>{{ info.revision ? '编辑资料' : '完善个人资料' }}</RouterLink>
          <RouterLink class="outline-action" to="/profile/security"><HomeIcon name="lock"/>账号安全</RouterLink>
        </div>
      </div>
    </div>
  </section>

  <div class="planet-columns">
    <div class="planet-stack">
      <section class="home-card about-card">
        <header>
          <h2><HomeIcon name="user"/>关于我</h2>
          <RouterLink class="quiet-link" to="/profile/edit">编辑<HomeIcon name="edit"/></RouterLink>
        </header>
        <dl class="about-facts">
          <div><dt>性别</dt><dd>{{ info.gender }}</dd></div>
          <div><dt>生日</dt><dd>{{ info.birthday || '未填写' }}</dd></div>
        </dl>
        <div class="profile-section">
          <h3><HomeIcon name="heart"/>兴趣爱好</h3>
          <div class="personal-tags" v-if="info.interests.length">
            <span v-for="tag in info.interests" :key="tag">{{ tag }}</span>
          </div>
          <RouterLink v-else class="empty-field" to="/profile/edit">＋ 添加喜欢的事物</RouterLink>
        </div>
        <div class="profile-section">
          <h3><HomeIcon name="chat"/>交流目的</h3>
          <div class="personal-tags mint-tags" v-if="info.goals.length">
            <span v-for="tag in info.goals" :key="tag">{{ tag }}</span>
          </div>
          <RouterLink v-else class="empty-field" to="/profile/edit">＋ 选择想在这里做的事</RouterLink>
        </div>
      </section>

      <section class="home-card personal-journal">
        <h2><HomeIcon name="edit"/>我的日记</h2>
        <p>还没有发布过日记。</p>
        <svg viewBox="0 0 128 80" aria-hidden="true">
          <g fill="none" stroke="currentColor" stroke-linejoin="round" stroke-linecap="round" stroke-width="1.8">
            <path d="M18 22q19-9 42 4 19-16 41-11l5 45q-24-3-43 8-19-9-42-4Z" fill="var(--color-intro-bg)"/>
            <path d="m60 26 3 42m-34-36q10-4 22 1m-21 9q10-4 21 0m22-14q9-7 18-6M9 10v10M4 15h10m89-1 4-9 4 9 9 3-9 4-4 9-4-9-9-4Z"/>
            <circle cx="84" cy="45" r="8"/><ellipse cx="84" cy="45" rx="15" ry="4" transform="rotate(-26 84 45)"/>
          </g>
        </svg>
      </section>
    </div>
    <div class="planet-stack">
      <section class="home-card type-summary">
        <header><h2><HomeIcon name="orbit"/>人格档案</h2>
          <RouterLink class="quiet-link" to="/onboarding">管理<HomeIcon name="right"/></RouterLink>
        </header>
        <template v-if="selected.length">
          <div class="type-letters" :data-mbti="mbtiGroup(personality?.type)" :aria-label="mbtiLabel(personality?.type || '')">
            <div v-for="letter in selected" :key="letter"><strong>{{ letter }}</strong>{{ poles[letter] }}</div>
          </div>
          <p class="source-line">{{ home.planet.sourceLabel }} · {{ personality?.confirmedAt?.slice(0,10) }} 确认</p>
        </template>
        <p v-else class="type-empty">你可以用 32 道日常情境题探索自己，也可以直接选择认同的类型。</p>
        <CharacterCard :code="personality?.type"/>
        <RouterLink class="outline-action" :to="personality?.type || personality?.progressId ? '/assessment' : '/onboarding'">
          {{ personality?.progressStatus ? home.planet.entryLabel : personality?.type ? '重新测评' : '建立人格档案' }}<HomeIcon name="arrow"/>
        </RouterLink>
      </section>
      <section class="home-card mood-card planet-mood">
        <header><h2><HomeIcon name="heart"/>今日心情</h2>
          <button class="quiet-link" @click="home.open('growth')">成长轨迹<HomeIcon name="right"/></button>
        </header>
        <MoodScale v-model="home.score"/>
        <button class="mood-save" @click="home.open('mood')">
          <HomeIcon name="edit"/>{{ home.today ? moods[home.today.score-1] + ' · 编辑心情' : '记录心情' }}
        </button>
      </section>
    </div>
  </div>
</template>
