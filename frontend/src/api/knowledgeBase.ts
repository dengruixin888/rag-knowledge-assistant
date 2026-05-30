import { http } from './http'
import type { CreateKnowledgeBaseRequest, KnowledgeBase } from '../types/api'

export async function listKnowledgeBases(keyword?: string) {
  const { data } = await http.get<KnowledgeBase[]>('/knowledge-bases', {
    params: { keyword: keyword || undefined },
  })
  return data
}

export async function getKnowledgeBase(id: number) {
  const { data } = await http.get<KnowledgeBase>(`/knowledge-bases/${id}`)
  return data
}

export async function createKnowledgeBase(payload: CreateKnowledgeBaseRequest) {
  const { data } = await http.post<KnowledgeBase>('/knowledge-bases', payload)
  return data
}

export async function deleteKnowledgeBase(id: number) {
  await http.delete(`/knowledge-bases/${id}`)
}
