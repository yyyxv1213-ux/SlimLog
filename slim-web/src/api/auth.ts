import { post } from './http'
import type { LoginRequest, RegisterRequest, TokenResponse, UserInfo } from '@/types'

export function loginApi(data: LoginRequest): Promise<TokenResponse> {
  return post<TokenResponse>('/auth/login', data)
}

export function registerApi(data: RegisterRequest): Promise<TokenResponse> {
  return post<TokenResponse>('/auth/register', data)
}

export function refreshApi(refreshToken: string): Promise<TokenResponse> {
  return post<TokenResponse>('/auth/refresh', { refreshToken })
}

export function logoutApi(): Promise<void> {
  return post<void>('/auth/logout')
}

export function getMeApi(): Promise<UserInfo> {
  // 这里用 get，http 已封装好
  return import('./http').then(({ get }) => get<UserInfo>('/auth/me'))
}
