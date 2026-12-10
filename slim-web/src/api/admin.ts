import { get, post, put, del } from './http'
import type { PageResult, FoodItem } from '@/types'

export interface AdminUserVO {
  id: number
  username: string
  nickname: string
  email?: string
  phone?: string
  status: number
  createTime: string
}

export function getUsersApi(page = 1, size = 10, keyword = ''): Promise<PageResult<AdminUserVO>> {
  return get<PageResult<AdminUserVO>>('/admin/users', { page, size, keyword })
}

export function updateUserStatusApi(id: number, status: number): Promise<void> {
  return put<void>(`/admin/users/${id}/status?status=${status}`)
}

export function getAdminFoodsApi(
  page = 1,
  size = 10,
  keyword = '',
  categoryId?: number
): Promise<PageResult<FoodItem>> {
  return get<PageResult<FoodItem>>('/admin/foods', { page, size, keyword, categoryId })
}

export function createFoodApi(data: Partial<FoodItem>): Promise<FoodItem> {
  return post<FoodItem>('/admin/foods', data)
}

export function updateFoodApi(id: number, data: Partial<FoodItem>): Promise<FoodItem> {
  return put<FoodItem>(`/admin/foods/${id}`, data)
}

export function deleteFoodApi(id: number): Promise<void> {
  return del<void>(`/admin/foods/${id}`)
}
