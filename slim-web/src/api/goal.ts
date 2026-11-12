import { get } from './http'
import type { GoalProgressVO } from '@/types'

export function getGoalProgressApi(): Promise<GoalProgressVO> {
  return get<GoalProgressVO>('/goal/progress')
}
