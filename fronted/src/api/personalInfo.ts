import { get, post } from './http'

export const presetAvatars = { lilac: '紫色山谷', sea: '薄荷海岸', dawn: '暖橙日落', blue: '深蓝夜空' }
export type Preset = keyof typeof presetAvatars
export type Avatar = Preset | `data:image/jpeg;base64,${string}`

export interface PersonalInfo {
  revision: number
  nickname: string
  avatar: Avatar
  gender: '未填写' | '男' | '女' | '其他'
  birthday: string | null
  bio: string
  interests: string[]
  goals: string[]
}

export interface Details {
  info: PersonalInfo
  interestOptions: string[]
  goalOptions: string[]
}

const path = '/users/me/details'
export const readDetails = () => get<Details>(path)
export const saveDetails = (form: PersonalInfo) => post<Details>(path, form)
