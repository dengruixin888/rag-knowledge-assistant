# Local Runtime Setup

## Model Environment Variables

The application reads model credentials from environment variables:

```powershell
$env:AIXORA_STORE_BASE_URL="http://localhost:65293/v1"
$env:AIXORA_STORE_API_KEY="your-chat-api-key"
$env:MODELSCOPE_API_KEY="your-modelscope-api-key"
```

Do not commit real API keys to the repository.

## PostgreSQL + pgvector

Start the local database:

```powershell
.\scripts\start-pgvector.ps1
```

Default connection:

```text
jdbc:postgresql://localhost:5432/postgres
username: postgres
password: postgres
```

The Docker image is `pgvector/pgvector:pg16`, and `docker/postgres/init/01-enable-vector.sql` enables the `vector` extension on first initialization.

The default embedding model is `Qwen/Qwen3-Embedding-8B`, so pgvector dimensions are configured as `4096`.
Because pgvector HNSW indexes do not support 4096-dimensional vectors, the local default index type is `none`.
For Spring AI OpenAI-compatible configuration, `EMBEDDING_BASE_URL` should be `https://api-inference.modelscope.cn` without the `/v1` suffix.

## Start the Application

```powershell
.\scripts\run-app-local.ps1
```

Then run the RAG evaluation script:

```powershell
.\scripts\run-rag-evaluation.ps1
```
