import { get } from './http'
import type { WeeklyReportVO } from '@/types'

export function getWeeklyReportApi(offset = 0): Promise<WeeklyReportVO> {
  return get<WeeklyReportVO>('/report/weekly', { offset })
}
