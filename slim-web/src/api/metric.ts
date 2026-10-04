import { get, post, del } from './http'
import type { MetricRequest, MetricVO } from '@/types'

export function saveMetricApi(data: MetricRequest): Promise<MetricVO> {
  return post<MetricVO>('/metric', data)
}

export function listMetricApi(startDate: string, endDate: string): Promise<MetricVO[]> {
  return get<MetricVO[]>('/metric/list', { startDate, endDate })
}

export function latestMetricApi(): Promise<MetricVO | null> {
  return get<MetricVO | null>('/metric/latest')
}

export function deleteMetricApi(id: number): Promise<void> {
  return del<void>(`/metric/${id}`)
}
