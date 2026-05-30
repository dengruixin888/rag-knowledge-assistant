# RAG Evaluation Attempt - 2026-05-29

## Result

The evaluation did not produce valid RAG retrieval metrics because the embedding provider rejected the request.

## Environment Checks

- PostgreSQL + pgvector container: running
- `vector` extension: enabled
- Spring Boot service: running on `localhost:8080`
- Chat model endpoint: `http://localhost:65293/v1/chat/completions` works
- Local model endpoint `/v1/embeddings`: not supported
- SiliconFlow `/v1/embeddings`: rejected with HTTP 403

## Failure

During document vectorization, the document was parsed and split successfully, and 64 chunks were inserted into `rag_chunk`.

Vector write failed because Spring AI called the embedding endpoint and received:

```text
HTTP 403 - Access denied: please complete identity verification before trying again.
```

Database state after the attempt:

```text
knowledge_base count: 1
knowledge_document count: 1
rag_chunk count: 64
document status: VECTORIZATION_FAILED
last_error_message: Vector store write failed for 64 chunks
```

## What This Means

The project runtime and pgvector database are configured correctly. The current blocker is the embedding API key/provider status, not PostgreSQL or the application startup.

Do not write hit rate, average retrieval count, or latency metrics into the resume until the embedding provider is available and `docs/rag-evaluation-result.json` is generated.

## Next Step

Complete SiliconFlow identity verification or use the ModelScope embedding endpoint:

```text
POST /v1/embeddings
base-url: https://api-inference.modelscope.cn
model: Qwen/Qwen3-Embedding-8B
dimension: 4096
```

Then rerun:

```powershell
.\scripts\run-rag-evaluation.ps1 -DocumentPath (Get-ChildItem docs -Filter *.md | Where-Object { $_.Name -like '*报告.md' } | Select-Object -First 1).FullName
```
