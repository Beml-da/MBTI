<script setup lang="ts">
import HomeLayout from '@/layouts/HomeLayout.vue'
import HomeIcon from '@/components/home/HomeIcon.vue'
import MoodScale from '@/components/home/MoodScale.vue'
import OrbitSky from '@/components/home/OrbitSky.vue'
import PlanetAvatar from '@/components/home/PlanetAvatar.vue'
import PlanetIllustration from '@/components/planet/PlanetIllustration.vue'
import HomePanels from './HomePanels.vue'
import { examples, useHome } from './home'
import '@/styles/home.css'

const home = useHome()
</script>

<template>
  <HomeLayout :nickname="home.nickname" :date-label="home.dateLabel" @navigate="home.open">
    <p v-if="home.storageError" class="home-error" role="alert">本机存储不可用，当前更改可能无法保留。</p>
    <section class="home-hero" aria-labelledby="home-welcome">
      <OrbitSky/>
      <div class="hero-planet"><PlanetIllustration animated/></div>
      <div class="hero-copy">
        <p class="hero-kicker"><HomeIcon name="sparkle"/> WELCOME BACK</p>
        <div class="hero-greeting">
          <h1 id="home-welcome">{{ home.greeting }}，<span :title="home.nickname">{{ home.nickname }}</span></h1>
          <RouterLink v-if="home.account.role === 'USER'" class="type-choice"
            :to="home.planet.current?.progressId && !home.planet.current.type ? '/assessment' : '/onboarding'">
            <HomeIcon name="leaf"/>{{ home.planet.failed ? '重新读档' : home.planet.current?.type || home.planet.entryLabel }}<HomeIcon name="right"/>
          </RouterLink>
          <button v-else class="type-choice" @click="home.open('profile')"><HomeIcon name="leaf"/>{{ home.data.type || '选择人格' }}<HomeIcon name="right"/></button>
        </div>
        <p class="hero-subtitle" v-if="home.planet.current?.type && home.planet.current.progressStatus">
          <RouterLink to="/assessment">{{ home.planet.entryLabel }} →</RouterLink>
        </p>
        <p v-else class="hero-subtitle">今天想和谁聊聊？</p>
        <button class="home-action" @click="home.open('ai')"><HomeIcon name="ai"/>继续与 AI 聊天<HomeIcon name="arrow"/></button>
      </div>
    </section>

    <div class="home-columns">
      <section class="home-card recent-card" aria-labelledby="recent-title">
        <header>
          <h2 id="recent-title"><HomeIcon name="chat"/>最近对话<small v-if="home.data.showExamples">示例</small></h2>
          <button class="quiet-link" @click="home.open('chat')">全部消息<HomeIcon name="right"/></button>
        </header>
        <div v-if="home.data.showExamples" class="recent-list">
          <button v-for="chat in examples.chats" :key="chat.id" @click="home.open(chat.id)">
            <PlanetAvatar :kind="chat.avatar"/>
            <span class="recent-content">
              <span class="name-line"><strong>{{ chat.name }}</strong><span class="home-tag" :class="{ mint: chat.id==='friend' }">{{ chat.type }}</span></span>
              <span class="last-message">{{ chat.last }}</span>
            </span>
            <span class="message-time">{{ chat.time }}</span>
          </button>
        </div>
        <div v-else class="home-empty"><HomeIcon name="chat"/>还没有对话记录</div>
      </section>

      <section class="home-card mood-card" aria-labelledby="mood-title">
        <header>
          <h2 id="mood-title"><HomeIcon name="heart"/>今天的心情</h2>
          <button class="quiet-link" @click="home.open('growth')">成长轨迹<HomeIcon name="right"/></button>
        </header>
        <MoodScale v-model="home.score"/>
        <button class="mood-save" @click="home.open('mood')">
          <HomeIcon :name="home.today ? 'check' : 'edit'"/>{{ home.today ? '已记录 · 编辑心情' : '记录心情' }}
        </button>
      </section>
    </div>

    <section class="home-card match-card" aria-labelledby="match-title">
      <header>
        <h2 id="match-title"><HomeIcon name="orbit"/>同频推荐<small v-if="home.data.showExamples">示例</small></h2>
        <button v-if="home.data.showExamples" class="quiet-link" @click="home.next"><HomeIcon name="refresh"/>换一位</button>
      </header>
      <div v-if="home.data.showExamples" :key="home.person.name" class="match-row" aria-live="polite">
        <PlanetAvatar :kind="home.person.avatar"/>
        <div class="match-content">
          <div class="name-line">
            <strong>{{ home.person.name }}</strong><span class="home-tag peach">{{ home.person.type }}</span>
            <span class="match-interests">{{ home.person.likes.join('  ·  ') }}</span>
          </div>
          <p>{{ home.person.reason }}</p>
        </div>
        <button class="outline-action" @click="home.open('discover')">查看主页<HomeIcon name="arrow"/></button>
      </div>
      <p v-else class="home-empty">暂时没有新的同频推荐</p>
    </section>
    <HomePanels :home="home"/>
  </HomeLayout>
</template>
