import { get } from './http'
import type { DashboardSummary } from '@/types'

export function getDashboardApi(): Promise<DashboardSummary> {
  return get<DashboardSummary>('/dashboard/today')
}
