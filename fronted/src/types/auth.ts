export interface SessionUser {
  id: number
  username: string
  email: string
  role: 'USER' | 'EDITOR' | 'ADMIN'
}

export interface Registration {
  username: string
  email: string
  password: string
  agreement: boolean
}

export type Policy = 'forgot' | 'terms' | 'privacy'
