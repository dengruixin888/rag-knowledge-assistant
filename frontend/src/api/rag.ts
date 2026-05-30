import { http } from './http'
import type {
  RagChatRequest,
  RagChatResponse,
  RagEvaluationRequest,
  RagEvaluationResponse,
} from '../types/api'

export async function askRag(payload: RagChatRequest) {
  const { data } = await http.post<RagChatResponse>('/api/chat', payload)
  return data
}

export async function evaluateRag(payload: RagEvaluationRequest) {
  const { data } = await http.post<RagEvaluationResponse>('/api/chat/evaluate', payload)
  return data
}
