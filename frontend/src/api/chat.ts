import { http } from './http'
import type { ChatAnswerResponse, ChatMessage, ChatSession } from '../types/api'

export async function createChatSession(payload: { title?: string; systemPrompt?: string }) {
  const { data } = await http.post<ChatSession>('/chat-sessions', payload)
  return data
}

export async function getChatSession(sessionId: number) {
  const { data } = await http.get<ChatSession>(`/chat-sessions/${sessionId}`)
  return data
}

export async function askChat(sessionId: number, message: string) {
  const { data } = await http.post<ChatAnswerResponse>(`/chat-sessions/${sessionId}/messages`, {
    message,
  })
  return data
}

export async function listChatMessages(sessionId: number) {
  const { data } = await http.get<ChatMessage[]>(`/chat-sessions/${sessionId}/messages`)
  return data
}
