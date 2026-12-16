import { computed, onUnmounted, reactive, ref, watch } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useProfileStore } from '@/stores/profile'
import type { SessionUser } from '@/types/auth'

export const navigation = [
  ['home', '首页'], ['ai', 'AI 陪伴'], ['discover', '遇见同频'],
  ['chat', '消息'], ['community', '星球广场'], ['growth', '成长轨迹'],
] as const
export type Panel = typeof navigation[number][0] | 'profile' | 'settings' | 'friend' | 'mood'
export const types = ['INTJ','INTP','ENTJ','ENTP','INFJ','INFP','ENFJ','ENFP','ISTJ','ISFJ','ESTJ','ESFJ','ISTP','ISFP','ESTP','ESFP']
export const moods = ['低落','有点累','平静','开心','超棒']
export const tags = ['放松','期待','满足','感动','疲惫','紧张','孤独','沮丧']

// 展示数据与账号、心情记录分开，便于后面替换为会话和推荐接口。
export const examples = {
  chats: [
    { id: 'ai', name: '小星', type: 'AI · INFJ', avatar: 'bot', time: '21:36', last: '今天也辛苦啦，有什么想和我分享的吗？' },
    { id: 'friend', name: '林间有风', type: '好友', avatar: 'sea', time: '昨天', last: '那就说好啦，周末一起去看《星际穿越》！' },
  ],
  suggestions: [
    { name: '落日收藏家', type: 'ENFP', avatar: 'dawn', likes: ['独立电影','城市漫步','摄影'], reason: '你们都喜欢独立电影和城市漫步，也许可以从最近看的一部电影聊起。', bio: '在不同的街角等日落，用相机记录普通的日子。' },
    { name: '远山微蓝', type: 'ISFP', avatar: 'blue', likes: ['露营','徒步','观星'], reason: '你们都喜欢周末徒步，也在寻找能一起分享沿途风景的伙伴。', bio: '在山里散步，偶尔在湖边搭一顶帐篷。' },
    { name: '树梢的雨', type: 'INFP', avatar: 'sea', likes: ['阅读','轻音乐','写作'], reason: '你们都喜欢在雨天听轻音乐，最近也在读同一位作家的小说。', bio: '喜欢安静的小书店，和没有标准答案的问题。' },
  ],
} as const

type Mood = { score: number; tags: string[] }
type PersonalData = { nickname: string; type: string; showExamples: boolean; records: Record<string, Mood> }
const pad = (value: number) => String(value).padStart(2, '0')
function localDay(date: Date) {
  return [date.getFullYear(), pad(date.getMonth()+1), pad(date.getDate())].join('-')
}

export function homeKey(account: SessionUser) {
  return 'personality-planet-home-' + account.id + '-' + account.username
}

export function useHome() {
  const account = useAuthStore().user!
  const key = homeKey(account)
  const planet = useProfileStore()
  const data = reactive<PersonalData>({ nickname: '', type: '', showExamples: true, records: {} })
  const storageError = ref(false)
  try {
    const saved = JSON.parse(localStorage.getItem(key) || 'null') as PersonalData | null
    if (saved) {
      if (typeof saved.nickname === 'string') data.nickname = saved.nickname
      if (types.includes(saved.type)) data.type = saved.type
      if (typeof saved.showExamples === 'boolean') data.showExamples = saved.showExamples
      for (const [date, entry] of Object.entries(saved.records || {})) {
        if (moods[entry?.score - 1] && Array.isArray(entry.tags)) data.records[date] = entry
      }
    }
  } catch { storageError.value = true }
  watch(data, () => {
    try {
      localStorage.setItem(key, JSON.stringify(data))
      storageError.value = false
    } catch { storageError.value = true }
  })

  const now = ref(new Date())
  const timer = window.setInterval(() => { now.value = new Date() }, 60000)
  onUnmounted(() => window.clearInterval(timer))
  const day = computed(() => localDay(now.value))
  const dateLabel = computed(() => new Intl.DateTimeFormat('zh-CN', {
    month: 'long', day: 'numeric', weekday: 'long',
  }).format(now.value).replace('星期', '  星期'))
  const greeting = computed(() => {
    const h = now.value.getHours()
    return h < 5 ? '夜深了' : h < 11 ? '早上好' : h < 14 ? '中午好' : h < 18 ? '下午好' : '晚上好'
  })
  const nickname = computed(() => data.nickname || account.username)
  const today = computed(() => data.records[day.value])
  const score = ref<number>()
  const labels = ref<string[]>([])
  watch(today, mood => { score.value = mood?.score }, { immediate: true })
  const panel = ref<Panel>('home')
  const index = ref(0)
  const person = computed(() => examples.suggestions[index.value % examples.suggestions.length]!)
  const profile = reactive({ nickname: '', type: '' })
  function open(target: Panel) {
    if (target === 'profile') {
      profile.nickname = data.nickname
      profile.type = data.type
    } else if (target === 'mood') {
      labels.value = [...(today.value?.tags || [])]
    }
    panel.value = target
  }
  function saveProfile() {
    data.nickname = profile.nickname.trim()
    data.type = profile.type
    open('home')
  }
  function saveMood() {
    if (!score.value) return
    data.records[day.value] = { score: score.value, tags: [...labels.value] }
    open('home')
  }
  const history = computed(() => Object.keys(data.records).sort().reverse().map(date => ({
    date, ...data.records[date]!,
  })))
  return reactive({ account, nickname, data, planet, dateLabel, greeting, storageError, today, score, labels,
    profile, panel, person, history, open, saveProfile, saveMood, next: () => index.value++ })
}

export type HomeState = ReturnType<typeof useHome>
