import { get } from './http'
import type { FoodCategory, FoodItem, PageResult } from '@/types'

export function getFoodCategoriesApi(): Promise<FoodCategory[]> {
  return get<FoodCategory[]>('/food/categories')
}

export function searchFoodApi(
  keyword: string,
  categoryId?: number,
  current = 1,
  size = 50
): Promise<PageResult<FoodItem>> {
  return get<PageResult<FoodItem>>('/food/search', { keyword, categoryId, current, size })
}

export function getCommonFoodApi(): Promise<FoodItem[]> {
  return get<FoodItem[]>('/food/common')
}
