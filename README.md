# RAG Knowledge Assistant

`RAG Knowledge Assistant` is a Spring Boot and Vue based knowledge base Q&A system built around document ingestion, vector retrieval, and chat-style answering.

It supports:

- Knowledge base creation and management
- Document upload and asynchronous vectorization
- RAG question answering with source citations
- Streaming chat responses
- Evaluation scripts for retrieval quality
- A Vue frontend for knowledge base, document, and chat workflows

## Tech Stack

- Backend: Java 21, Spring Boot 3.5, Spring AI 1.1, PostgreSQL + pgvector
- Frontend: Vue 3, Vite, Element Plus, Pinia, Vue Router
- Document parsing: PDF, Markdown, Tika, HTML/Jsoup
- Embedding / LLM access: OpenAI-compatible chat endpoint + embedding provider via environment variables

## Project Structure

- `src/main/java` - Spring Boot backend code
- `src/main/resources` - application config and SQL schema
- `frontend` - Vue frontend
- `scripts` - local startup and evaluation scripts
- `docker` - PostgreSQL / pgvector initialization
- `docs` - project notes and evaluation materials

## Core Capabilities

### Knowledge Base Management

- Create, query, list, and delete knowledge bases
- Keep document ownership scoped to a knowledge base

### Document Management

- Upload documents into a knowledge base
- Track document vectorization status
- Revectorize or delete existing documents

### RAG Chat

- Standard chat response API
- Streaming response API based on Server-Sent Events
- Source citation extraction and context assembly
- Optional evaluation workflow for retrieval quality

### Frontend

- Dashboard and knowledge base views
- Document upload and status tracking
- Chat session management
- RAG evaluation screen

## Requirements

- Java 21
- Maven Wrapper
- Node.js 20+ and npm
- Docker Desktop
- A running PostgreSQL instance with `pgvector`
- Valid API credentials for chat and embedding services

## Environment Variables

The backend reads configuration from environment variables.

Required:

- `AIXORA_STORE_API_KEY`
- `MODELSCOPE_API_KEY` or `SILICONFLOW_API_KEY`

Optional:

- `AIXORA_STORE_BASE_URL` default: `http://localhost:65293/v1`
- `EMBEDDING_BASE_URL` default: `https://api-inference.modelscope.cn`
- `EMBEDDING_MODEL` default: `Qwen/Qwen3-Embedding-8B`
- `POSTGRES_URL` default: `jdbc:postgresql://localhost:5432/postgres`
- `POSTGRES_USERNAME` default: `postgres`
- `POSTGRES_PASSWORD` default: `postgres`
- `PGVECTOR_DIMENSIONS` default: `4096`
- `PGVECTOR_INDEX_TYPE` default: `none`

## Quick Start

### 1. Start PostgreSQL + pgvector

```powershell
.\scripts\start-pgvector.ps1
```

This starts the `postgres` service from [docker-compose.yml](/E:/AI Student Project/docker-compose.yml).

### 2. Start the backend

Make sure the required environment variables are available in your user environment, then run:

```powershell
.\scripts\run-app-local.ps1
```

The backend starts on `http://localhost:8080`.

### 3. Start the frontend

```powershell
cd frontend
npm install
npm run dev
```

The frontend runs through Vite, usually on `http://localhost:5173`.

## Build and Test

Backend:

```powershell
.\mvnw.cmd test
```

Frontend:

```powershell
cd frontend
npm run build
```

## Main API Endpoints

Knowledge bases:

- `POST /knowledge-bases`
- `GET /knowledge-bases`
- `GET /knowledge-bases/{id}`
- `DELETE /knowledge-bases/{id}`

Documents:

- `POST /knowledge-bases/{knowledgeBaseId}/documents`
- `GET /knowledge-bases/{knowledgeBaseId}/documents`
- `GET /documents/{documentId}/status`
- `DELETE /documents/{documentId}`
- `POST /documents/{documentId}/revectorize`

RAG chat:

- `POST /api/chat`
- `POST /api/chat/stream`
- `POST /api/chat/evaluate`

Chat session management:

- `POST /chat-sessions`
- `GET /chat-sessions/{sessionId}`
- `POST /chat-sessions/{sessionId}/messages`
- `POST /chat-sessions/{sessionId}/messages/stream`
- `GET /chat-sessions/{sessionId}/messages`

## Evaluation Script

The repository includes a local evaluation script:

```powershell
.\scripts\run-rag-evaluation.ps1
```

By default it:

- creates a temporary knowledge base
- uploads `docs/rag-evaluation-corpus.md`
- waits for vectorization to finish
- calls `/api/chat/evaluate`
- writes the result to `docs/rag-evaluation-result.json`

## Notes

- Local runtime files such as `storage/`, `.codex_tmp/`, PDFs, DOCX files, and private materials are intentionally ignored by `.gitignore`.
- The backend document storage root is `storage/documents`.
- The database schema is initialized from [schema.sql](/E:/AI Student Project/src/main/resources/schema.sql).
