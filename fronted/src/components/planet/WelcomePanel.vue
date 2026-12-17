<script setup lang="ts">
import PlanetIllustration from './PlanetIllustration.vue'
import { mbtiGroup, mbtiLabel } from '@/mbti'

defineProps<{ isRegister: boolean }>()
</script>

<template>
  <section class="welcome-panel" aria-labelledby="welcome-title">
    <div class="intro-tag"><span class="status-dot"></span> {{ isRegister ? '每一种你，都值得被遇见' : '一颗属于你的精神小星球' }}</div>
    <h1 v-if="isRegister" id="welcome-title">让真实的你，<br>遇见<span>同频的世界。</span></h1>
    <h1 v-else id="welcome-title">世界很大，<br>总有一颗星球<span>懂你。</span></h1>
    <p v-if="isRegister" class="welcome-description">不必成为别人，做自己就很好。<br>从一颗小小星球开始，发现属于你的无限可能。</p>
    <p v-else class="welcome-description">从认识自己，到遇见同频的人。<br>在这里，每一种性格都能找到自在的归属。</p>

    <div class="planet-scene">
      <PlanetIllustration :animated="!isRegister" />

      <div class="persona-chip persona-infp"><span class="persona-icon"><svg class="icon"><use href="#icon-leaf"/></svg></span><span><strong :data-mbti="mbtiGroup('INFP')">{{ mbtiLabel('INFP') }}</strong><small>温柔的理想主义者</small></span><span class="chip-sparkle">✧</span></div>
      <div class="persona-chip persona-enfj"><span class="persona-icon"><svg class="icon"><use href="#icon-sparkle"/></svg></span><span><strong :data-mbti="mbtiGroup('ENFJ')">{{ mbtiLabel('ENFJ') }}</strong><small>温暖的同行者</small></span></div>
      <div class="floating-message"><span class="message-dot"></span> {{ isRegister ? '很高兴，在这里遇见你。' : '今天也可以，慢慢来。' }}<span class="message-heart">♡</span></div>
      <div class="scene-caption"><span></span> 16 种人格，万千种独特的你 <span></span></div>
    </div>

    <div class="feature-list">
      <div class="feature"><span class="feature-icon feature-purple"><svg class="icon"><use href="#icon-heart"/></svg></span><div><h2>AI 人格陪伴</h2><p>总有回应，接住你的心情</p></div></div>
      <div class="feature"><span class="feature-icon feature-mint"><svg class="icon"><use href="#icon-orbit"/></svg></span><div><h2>遇见同频的人</h2><p>让每一次相遇更有默契</p></div></div>
      <div class="feature"><span class="feature-icon feature-peach"><svg class="icon"><use href="#icon-leaf"/></svg></span><div><h2>记录点滴成长</h2><p>看见每一个细微的自己</p></div></div>
    </div>
  </section>
</template>
