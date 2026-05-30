import { http } from './http'
import type { DocumentStatus, KnowledgeDocument } from '../types/api'

export async function listDocuments(
  knowledgeBaseId: number,
  params: { keyword?: string; status?: DocumentStatus | '' },
) {
  const { data } = await http.get<KnowledgeDocument[]>(
    `/knowledge-bases/${knowledgeBaseId}/documents`,
    {
      params: {
        keyword: params.keyword || undefined,
        status: params.status || undefined,
      },
    },
  )
  return data
}

export async function uploadDocument(knowledgeBaseId: number, file: File) {
  const formData = new FormData()
  formData.append('file', file)
  const { data } = await http.post<KnowledgeDocument>(
    `/knowledge-bases/${knowledgeBaseId}/documents`,
    formData,
    { headers: { 'Content-Type': 'multipart/form-data' } },
  )
  return data
}

export async function getDocumentStatus(documentId: number) {
  const { data } = await http.get<KnowledgeDocument>(`/documents/${documentId}/status`)
  return data
}

export async function deleteDocument(documentId: number) {
  await http.delete(`/documents/${documentId}`)
}

export async function revectorizeDocument(documentId: number) {
  const { data } = await http.post<KnowledgeDocument>(`/documents/${documentId}/revectorize`)
  return data
}
