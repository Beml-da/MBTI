import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useProfileStore } from '@/stores/profile'
import { useAuthStore } from '@/stores/auth'
import { ApiError } from '@/api/http'
import { skip, type Profile } from '@/api/profile'

export function useOnboarding() {
  const profiles = useProfileStore()
  const auth = useAuthStore()
  const router = useRouter()
  const busy = ref(false)
  const error = ref('')
  const conflict = ref(false)

  async function run(action: () => Promise<void>) {
    if (busy.value) return
    busy.value = true
    error.value = ''
    conflict.value = false
    try {
      await action()
    } catch (e) {
      if (e instanceof ApiError && e.status === 401) {
        auth.user = null
        await router.replace({ name: 'login' })
      } else {
        conflict.value = e instanceof ApiError && e.status === 409
        error.value = e instanceof ApiError ? e.message : '暂时连接不上星球，请重试。'
      }
    } finally {
      busy.value = false
    }
  }

  async function home(profile: Profile) {
    const firstChoice = !profiles.current?.type && profile.type
      && ['NEW', 'PENDING'].includes(profiles.current?.state || '')
    profiles.current = profile
    await router.replace(firstChoice ? { name: 'edit-profile', query: { welcome: '1' } } : { name: 'home' })
  }

  function pause() {
    return run(async () => {
      const profile = profiles.current!
      await home(['ACTIVE', 'SKIPPED'].includes(profile.state) ? profile : await skip(profile.revision))
    })
  }

  return { profiles, auth, router, busy, error, conflict, run, home, pause }
}
