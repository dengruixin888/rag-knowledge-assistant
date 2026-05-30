# RAG Project Evaluation Corpus

## Project Overview

This project is a Java backend RAG knowledge base system based on Spring Boot, Spring AI, PostgreSQL, and pgvector.
It supports knowledge base management, document upload, asynchronous vectorization, hybrid retrieval, query rewrite, rule based reranking, SSE streaming, citation tracing, and retrieval evaluation.

## Document Upload And Vectorization

The document upload flow starts in DocumentManagementService.
After upload, the file is stored locally and a knowledge_document record is created.
The document status starts as PENDING_VECTORIZATION.
DocumentVectorizationTaskExecutor triggers asynchronous vectorization.
DocumentVectorizationService changes the status to PROCESSING_VECTORIZATION, parses the file, cleans the text, splits it into chunks, writes chunk text to rag_chunk, writes embeddings to pgvector, and finally marks the document as VECTORIZED.
If vectorization fails, the status becomes VECTORIZATION_FAILED.

## Chunk Metadata

Every chunk keeps metadata fields including kb_id, file_id, file_name, file_type, page_number, and chunk_index.
kb_id is used to isolate knowledge bases.
file_id is used to delete old vectors and trace the document source.
file_name, page_number, and chunk_index are used in sourceList for citation tracing.

## Hybrid Retrieval

DocumentRetriever implements hybrid retrieval.
It first calls pgvector through Spring AI VectorStore to get semantic vector candidates.
It also calls JdbcChunkTextRepository to search the rag_chunk table for keyword candidates.
Candidates are merged by file_id, page_number, and chunk_index.
If a chunk appears in both vector retrieval and keyword retrieval, the retrieval_channel becomes hybrid.
Otherwise the channel is vector or keyword.

## Query Rewrite

QueryRewriteService rewrites user questions before retrieval.
The purpose is to remove polite fillers and keep key entities, dates, technical terms, and constraints.
If query rewrite fails, the original question is used as fallback.

## Rule Based Reranking

RuleBasedDocumentReranker is not a model reranker.
It scores candidate chunks by keyword matches in chunk text, keyword matches in file name, keyword_score from keyword retrieval, retrieval_channel boost, and length score.
The channel boost prefers hybrid candidates over vector candidates and keyword candidates.

## Citation Tracing

RagAnswerer asks the model to answer only from context and cite sources with numbers such as [0] and [1].
CitationExtractor parses citation numbers with a regular expression.
Valid citation numbers mark the matching RagSourceResponse as cited.
Invalid citation numbers are returned in invalidCitationNumbers.

## Evaluation Endpoint

RagEvaluationService powers the /api/chat/evaluate endpoint.
It evaluates a question list with expectedKeywords.
The response includes total, hitCount, hitRate, averageRetrievedCount, averageElapsedMs, totalElapsedMs, vectorHitCount, keywordHitCount, rewrittenQuestion, retrievalStrategy, and sources.
This endpoint evaluates retrieval hit quality, not full answer quality.

## Engineering Improvements

The application stores model API keys in environment variables instead of hardcoding them in application.yml.
PgVectorStore writes documents in batches and throws an exception if any vector batch fails.
PgVectorWriter uses Spring Retry for vector write failures.
The local evaluation setup uses ModelScope Qwen/Qwen3-Embedding-8B with 4096 dimensional embeddings.
Because pgvector HNSW does not support 4096 dimensions, the local pgvector index type is none for this evaluation.

## Current Limitations

The project is not a production grade RAG platform yet.
It does not include authentication, tenant permission isolation, object storage, task queues, vector version switching, monitoring, rate limiting, BM25 retrieval, or a model based reranker.
The keyword retrieval is a lightweight SQL LIKE implementation, not BM25.
The reranker is rule based, not bge-reranker or Cross Encoder.
