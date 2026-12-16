<script setup lang="ts">
import { useTheme } from '@/composables/useTheme'

withDefaults(defineProps<{ brandLink?: string }>(), { brandLink: '/login' })
const { isDark, toggleTheme } = useTheme()
</script>

<template>
  <div class="login-page">
    <header class="site-header">
      <RouterLink class="brand" :to="brandLink" aria-label="人格星球首页">
        <span class="brand-mark"><svg class="icon"><use href="#icon-planet"/></svg></span>
        <span class="brand-copy"><strong>人格星球</strong><span>PERSONALITY PLANET</span></span>
      </RouterLink>
      <div class="header-actions">
        <p class="header-note"><span class="tiny-star">✦</span> 让每一种你，都被温柔以待</p>
        <button class="theme-toggle" type="button" role="switch" :aria-checked="isDark" aria-label="夜间模式" :title="isDark ? '切换到日间模式' : '切换到夜间模式'" @click="toggleTheme">
          <svg class="icon" aria-hidden="true"><use :href="isDark ? '#icon-moon' : '#icon-sun'"/></svg>
          <span>夜间模式</span>
          <span class="theme-switch-track" aria-hidden="true"><span class="theme-switch-thumb"></span></span>
        </button>
      </div>
    </header>

    <slot />

    <footer class="site-footer"><span>© {{ new Date().getFullYear() }} 人格星球</span><span class="footer-message"><span aria-hidden="true">✦</span> 每一种性格，都有自己的光。</span><span class="footer-ending">探索人格 · 连接彼此</span></footer>
    <slot name="dialog" />
  </div>
</template>
