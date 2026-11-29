import { get, post, del } from './http'
import type { WaterDayVO, WaterRecordVO, WaterAddRequest } from '@/types'

export function getWaterTodayApi(date?: string): Promise<WaterDayVO> {
  return get<WaterDayVO>('/water/today', date ? { date } : {})
}

export function addWaterApi(data: WaterAddRequest): Promise<WaterRecordVO> {
  return post<WaterRecordVO>('/water', data)
}

export function deleteWaterApi(id: number): Promise<void> {
  return del<void>(`/water/${id}`)
}
