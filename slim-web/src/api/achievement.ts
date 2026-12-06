import { get } from './http'
import type { AchievementVO } from '@/types'

export function getAchievementsApi(): Promise<AchievementVO[]> {
  return get<AchievementVO[]>('/achievement/list')
}
