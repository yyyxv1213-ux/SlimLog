import { get, post, del } from './http'
import type { ExerciseType, ExerciseRecordVO, EnergyBalanceVO, ExerciseRecordRequest } from '@/types'

export function getExerciseTypesApi(category?: string): Promise<ExerciseType[]> {
  return get<ExerciseType[]>('/exercise/types', category ? { category } : {})
}

export function getExerciseRecordsApi(date?: string): Promise<ExerciseRecordVO[]> {
  return get<ExerciseRecordVO[]>('/exercise/records', date ? { date } : {})
}

export function addExerciseRecordApi(data: ExerciseRecordRequest): Promise<ExerciseRecordVO> {
  return post<ExerciseRecordVO>('/exercise/records', data)
}

export function deleteExerciseRecordApi(id: number): Promise<void> {
  return del<void>(`/exercise/records/${id}`)
}

export function getEnergyBalanceApi(date?: string): Promise<EnergyBalanceVO> {
  return get<EnergyBalanceVO>('/exercise/balance', date ? { date } : {})
}
