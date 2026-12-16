import { defineStore } from 'pinia'
import { getProfile, type Profile } from '@/api/profile'
import { ApiError } from '@/api/http'

export const useProfileStore = defineStore('profile', {
  state: () => ({
    current: null as Profile | null,
    failed: false,
    visitHome: false,
  }),
  getters: {
    entryLabel({ current }) {
      if (current?.progressStatus === 'PENDING') return '查看待确认结果'
      if (current?.progressStatus === 'DRAFT') return '继续答题'
      return current?.type ? '修改或重新测评' : '建立人格档案'
    },
    sourceLabel({ current }) {
      const source = current?.source
      return source ? { MANUAL: '手动选择', QUIZ: '问卷确认', ADJUSTED: '问卷后调整' }[source] : ''
    },
  },
  actions: {
    async load() {
      try {
        this.current = await getProfile()
        this.failed = false
        this.visitHome = false
      } catch (error) {
        if (error instanceof ApiError && error.status === 401) throw error
        this.failed = true
      }
    },
  },
})
