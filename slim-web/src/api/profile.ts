import { get, put } from './http'
import type { ProfileRequest, ProfileVO } from '@/types'

export function getProfileApi(): Promise<ProfileVO> {
  return get<ProfileVO>('/profile')
}

export function saveProfileApi(data: ProfileRequest): Promise<ProfileVO> {
  return put<ProfileVO>('/profile', data)
}
