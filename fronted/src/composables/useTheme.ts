import { computed, readonly, ref } from 'vue'

type Theme = 'light' | 'dark'

const themeStorageKey = 'personality-planet-theme'
const theme = ref<Theme>(document.documentElement.dataset.theme === 'light' ? 'light' : 'dark')
const isDark = computed(() => theme.value === 'dark')

function applyTheme(nextTheme: Theme, persist = true) {
  theme.value = nextTheme
  document.documentElement.dataset.theme = nextTheme
  document.documentElement.style.colorScheme = nextTheme
  document.documentElement.style.backgroundColor = nextTheme === 'dark' ? '#0b0b10' : '#f8f9fd'
  document.querySelector('meta[name="theme-color"]')?.setAttribute(
    'content', nextTheme === 'dark' ? '#0b0b10' : '#f8f9fd',
  )
  if (persist) {
    try {
      localStorage.setItem(themeStorageKey, nextTheme)
    } catch {
      // Theme switching also works when a preference cannot be saved.
    }
  }
}

function toggleTheme() {
  applyTheme(isDark.value ? 'light' : 'dark')
}

function syncTheme(event: StorageEvent) {
  if (event.key !== themeStorageKey) return
  if (event.newValue === 'light' || event.newValue === 'dark') {
    applyTheme(event.newValue, false)
  } else if (event.newValue === null) {
    applyTheme('dark', false)
  }
}

applyTheme(theme.value, false)
window.addEventListener('storage', syncTheme)
if (import.meta.hot) {
  import.meta.hot.dispose(() => window.removeEventListener('storage', syncTheme))
}

export function useTheme() {
  return { theme: readonly(theme), isDark, toggleTheme }
}
