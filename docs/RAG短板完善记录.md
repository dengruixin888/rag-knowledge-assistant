# RAG 短板完善记录

本次改造目标是把项目从“基础 RAG Demo”补强到更适合大模型应用开发实习面试的程度。

## 已完成改造

1. 配置安全
   - `src/main/resources/application.yml`
   - 模型密钥改为环境变量：`AIXORA_STORE_API_KEY`、`SILICONFLOW_API_KEY`。
   - 代码和主配置中不再保留真实 API key。

2. 文档状态和 RAG 提示词乱码修复
   - `DocumentManagementService.java`
   - `RagAnswerer.java`
   - `ContextBuilder.java`
   - 文档状态文案、RAG system prompt、上下文来源字段改为可读中文。

3. 混合检索
   - 新增 `rag_chunk` 表，保存 chunk 文本和 metadata。
   - 新增 `ChunkTextRepository`、`JdbcChunkTextRepository`。
   - 文档向量化时同时写入 pgvector 和 `rag_chunk`。
   - 提问时执行“向量召回 + 关键词召回 + 规则重排”。

4. Query Rewrite
   - 新增 `QueryRewriteService`。
   - RAG 提问默认先把用户问题改写成更适合检索的查询。
   - 请求中可通过 `enableQueryRewrite=false` 关闭。

5. 重排命名更准确
   - 原 `DocumentReranker` 改为 `RuleBasedDocumentReranker`。
   - 明确当前是规则重排，不冒充模型 rerank。

6. 引用校验和检索指标
   - `ChatResponse` 新增原问题、改写问题、检索策略、向量召回数、关键词召回数、引用数量、无效引用编号。
   - `CitationExtractor` 会识别模型输出中不存在的引用编号。

7. 评估接口增强
   - `/api/chat/evaluate` 返回平均召回数量、平均耗时、每题向量/关键词召回数量、改写问题和检索策略。

8. 写入失败处理
   - `PgVectorStore` 现在只要有 batch 写入失败就抛异常。
   - 文档不会在部分向量写入失败时被误标记为 `VECTORIZED`。

9. 删除一致性
   - 删除文档时会同步删除 pgvector 中对应 `file_id` 的向量。
   - `rag_chunk` 通过数据库外键 `ON DELETE CASCADE` 跟随文档记录清理。

## 面试时可以这样讲

> 我后续对项目做了 RAG 能力增强。原来只有向量检索和规则重排，现在上传文档时会额外把 chunk 文本保存到 `rag_chunk` 表，提问时同时走 pgvector 向量召回和数据库关键词召回，再做规则融合重排。为了提升检索命中，我增加了 Query Rewrite，把用户口语化问题改写成更适合检索的查询。同时我没有把规则重排包装成模型 rerank，而是明确命名为 `RuleBasedDocumentReranker`。工程上我把 API key 改成环境变量，修复了乱码提示词，补了引用编号校验和评估指标，也修复了 batch 写入失败但文档状态仍成功的问题。
