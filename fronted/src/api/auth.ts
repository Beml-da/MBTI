import { ApiError, get, post } from './http'
import type { Registration, SessionUser } from '@/types/auth'

export function register(input: Registration) {
  return post<SessionUser>('/auth/register', input)
}

export function login(identifier: string, password: string) {
  return post<SessionUser>('/auth/login', { identifier, password })
}

export async function getSession(): Promise<SessionUser | null> {
  try {
    return await get<SessionUser>('/auth/me')
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export function logout() {
  return post<void>('/auth/logout', {})
}

export function changePassword(input: { currentPassword: string; newPassword: string; confirmation: string }) {
  return post<void>('/auth/password', input)
}

export const getSessions = () => get<{ others: number }>('/auth/sessions')
export const logoutOthers = () => post<{ ended: number }>('/auth/sessions/logout-others', {})
