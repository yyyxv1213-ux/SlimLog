import { get, post } from './http'
import type { SuggestionItem } from '@/types'

export function getSuggestionApi(date?: string): Promise<SuggestionItem[]> {
  return get<SuggestionItem[]>('/suggestion', date ? { date } : {})
}

export function regenerateSuggestionApi(): Promise<SuggestionItem[]> {
  return post<SuggestionItem[]>('/suggestion/regenerate')
}
