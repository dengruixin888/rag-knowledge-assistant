export type KnowledgeBase = {
  id: number
  name: string
  description: string | null
  createdAt: string
  updatedAt: string
}

export type CreateKnowledgeBaseRequest = {
  name: string
  description?: string
}

export type DocumentStatus =
  | 'PENDING_VECTORIZATION'
  | 'PROCESSING_VECTORIZATION'
  | 'VECTORIZED'
  | 'VECTORIZATION_FAILED'

export type KnowledgeDocument = {
  id: number
  knowledgeBaseId: number
  fileName: string
  contentType: string | null
  fileSize: number
  status: DocumentStatus
  statusMessage: string
  vectorizationRequestCount: number
  lastVectorizationRequestedAt: string | null
  lastErrorMessage: string | null
  createdAt: string
  updatedAt: string
}

export type RagChatRequest = {
  question: string
  kdId: string
  conversationId?: string
  fileType?: string
  topK: number
  similarityThreshold: number
  stream: boolean
  enableQueryRewrite?: boolean
}

export type RagSource = {
  serialNumber: number
  fileName: string
  pageNumber: string | null
  chunkIndex: string | null
  context: string
  cited: boolean
  rerankScore: number | null
  retrievalChannel: string | null
}

export type RagChatResponse = {
  message: string
  sourceList: RagSource[]
  originalQuestion: string
  rewrittenQuestion: string
  retrievalStrategy: string
  vectorHitCount: number
  keywordHitCount: number
  citedSourceCount: number
  invalidCitationNumbers: number[]
}

export type RagEvaluationQuestion = {
  question: string
  expectedKeywords: string[]
}

export type RagEvaluationRequest = {
  kdId: string
  fileType?: string
  topK?: number
  similarityThreshold?: number
  questions: RagEvaluationQuestion[]
}

export type RagEvaluationItem = {
  question: string
  hit: boolean
  retrievedCount: number
  vectorHitCount: number
  keywordHitCount: number
  rewrittenQuestion: string
  retrievalStrategy: string
  elapsedMs: number
  sources: RagSource[]
}

export type RagEvaluationResponse = {
  total: number
  hitCount: number
  hitRate: number
  averageRetrievedCount: number
  averageElapsedMs: number
  totalElapsedMs: number
  items: RagEvaluationItem[]
}

export type ChatSession = {
  id: number
  title: string
  systemPrompt: string | null
  createdAt: string
  updatedAt: string
}

export type ChatMessage = {
  id: number
  sessionId: number
  role: 'USER' | 'ASSISTANT'
  content: string
  createdAt: string
}

export type ChatAnswerResponse = {
  userMessage: ChatMessage
  assistantMessage: ChatMessage
}

export type ErrorResponse = {
  code: string
  message: string
  timestamp: string
}

export type StructuredExtractResponse = {
  name: string | null
  age: string | null
  city: string | null
  gender: string | null
}
