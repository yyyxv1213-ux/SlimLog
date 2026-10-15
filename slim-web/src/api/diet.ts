import { get, post, del } from './http'
import type { DietRecord, DietSaveRequest, DietSummaryVO } from '@/types'

export function getDietApi(date: string): Promise<DietRecord[]> {
  return get<DietRecord[]>('/diet', { date })
}

export function saveDietApi(data: DietSaveRequest): Promise<DietRecord> {
  return post<DietRecord>('/diet', data)
}

export function deleteDietApi(id: number): Promise<void> {
  return del<void>(`/diet/${id}`)
}

export function getDietSummaryApi(date: string): Promise<DietSummaryVO> {
  return get<DietSummaryVO>('/diet/summary', { date })
}
