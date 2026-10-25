import { get, post } from './http'
import type { NutritionTarget } from '@/types'

export function getNutritionTargetApi(date?: string): Promise<NutritionTarget> {
  return get<NutritionTarget>('/nutrition/target', date ? { date } : {})
}

export function regenerateNutritionApi(): Promise<NutritionTarget> {
  return post<NutritionTarget>('/nutrition/regenerate')
}
