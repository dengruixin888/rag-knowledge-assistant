import { http } from './http'
import type { StructuredExtractResponse } from '../types/api'

export async function extractStructuredInfo(message: string) {
  const { data } = await http.post<StructuredExtractResponse>('/Json/chat', null, {
    params: { message },
  })
  return data
}
