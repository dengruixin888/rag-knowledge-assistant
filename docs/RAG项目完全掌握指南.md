# RAG 项目完全掌握指南

这份文档只讲当前项目里已经落地的 RAG 主链路，目标是让你能做到三件事：

1. 看懂代码从哪里进、从哪里出。
2. 能自己用接口跑通一次完整流程。
3. 面试时能用自己的话讲清楚设计、难点和取舍。

## 1. 项目现在补到了什么程度

当前项目已经形成了一个最小可用闭环：

```text
创建知识库
-> 上传文档
-> 保存本地文件和文档记录
-> 解析文档为 Document
-> 清洗文本
-> 切分 chunk
-> 写入 pgvector
-> 用户按知识库提问
-> 向量检索
-> 组装上下文
-> 调用大模型回答
-> 返回答案和引用来源
```

这条链路不是“最终生产级系统”，但已经从零散组件变成了可以讲进简历的 RAG 项目骨架。

## 2. 你要先记住的整体分层

项目分成四块：

```text
knowledgebase        知识库管理
documentmanagement   文档上传、状态、文件保存
rag                  RAG 入库和问答
chatmanagement       普通多轮聊天和 SSE 流式返回
```

这四块的关系是：

```text
knowledgebase 创建一个容器
documentmanagement 把文件放进容器
rag 把文件变成可检索的向量，并基于向量回答问题
chatmanagement 负责普通聊天能力，后续可以和 RAG 流式回答合并
```

## 3. 文档入库链路

入口有两个。

第一个是正式文档管理入口：

```text
POST /knowledge-bases/{knowledgeBaseId}/documents
```

对应代码：

```text
DocumentManagementController.upload
-> DocumentManagementService.upload
-> DocumentStorageService.store
-> KnowledgeDocumentRepository.save
-> DocumentVectorizationService.vectorize
```

第二个是 RAG 调试入口：

```text
POST /parser/upload
```

对应代码：

```text
ParserController.upload
-> ParserFactory.documents
-> Cleaner.cleaner
-> Splitter.documentSplitter
-> RagVectorStore.add
```

正式讲项目时，优先讲第一个入口，因为它包含“知识库、文档记录、状态流转、本地文件保存、向量化”这些更像真实业务系统的内容。

## 4. DocumentVectorizationService 是核心

新补的核心类是：

```text
src/main/java/com/example/ragknowledgeassistant/rag/indexing/DocumentVectorizationService.java
```

它把之前分散在测试里的流程收口成正式服务：

```text
1. 根据 knowledge_document 的 storagePath 找到本地文件
2. 把本地文件包装成 MultipartFile
3. 调用 ParserFactory 解析文件
4. 调用 Cleaner 清洗文本
5. 调用 Splitter 切分 chunk
6. 调用 RagVectorStore 写入 pgvector
7. 成功后把文档状态更新为 VECTORIZED
8. 失败后把文档状态更新为 VECTORIZATION_FAILED
```

面试时可以这样说：

```text
我把文档向量化流程单独封装成 DocumentVectorizationService，避免 Controller 或文档管理 Service 直接堆解析、清洗、切分、入库逻辑。这样上传文档和重新向量化都能复用同一条流程，后续如果改成异步任务，也只需要调整这一层的调用方式。
```

## 5. ParserFactory 怎么理解

对应代码：

```text
src/main/java/com/example/ragknowledgeassistant/rag/Parser/ParserFactory.java
```

它的职责是根据文件类型选择解析器：

```text
pdf  -> PdfParser
txt  -> TextParser
md   -> MdParser
json -> JsonParser
doc/docx -> FileParser
其他 -> TikaParser
```

你要理解的不是“每个 Reader 的 API 怎么背”，而是这个设计：

```text
上层只关心得到 List<Document>
具体 PDF、TXT、Markdown 怎么读，由不同 Parser 负责
ParserFactory 负责分发
```

这就是一个简单的工厂模式。

## 6. metadata 为什么重要

RAG 不只是把文本存进向量库，还要知道这些文本来自哪里。

现在统一使用这些 metadata key：

```text
kb_id        知识库 ID
file_id      文档 ID
file_name    原始文件名
file_type    文件类型
source       文件来源路径
page_number  页码或段落序号
chunk_index  切块编号
```

它们会影响三件事：

```text
1. 检索过滤：只查某个知识库，例如 kb_id == '1'
2. 引用来源：告诉用户答案来自哪个文件、哪一页、哪个 chunk
3. 删除重建：重新向量化前按 file_id 删除旧向量
```

面试时如果被问“为什么要统一 metadata”，你可以答：

```text
因为 RAG 后半段的检索过滤和引用来源都依赖 metadata。如果解析阶段叫 kbId，检索阶段叫 kb_id，就会导致过滤条件失效或引用信息取不到。所以我把知识库 ID、文档 ID、文件名、文件类型、页码和 chunk 编号统一成固定 key。
```

## 7. 清洗和切分

清洗器：

```text
PdfContextCleaner
```

它做的是格式清洗，不是语义理解：

```text
去控制字符
统一换行
去行首行尾空格
压缩多余空行
压缩连续空格
```

切分器：

```text
CustomSplitter
```

当前参数：

```text
chunkSize = 800
overlap = 150
```

你要会解释 overlap：

```text
如果完全硬切，一句话或一个知识点可能被切断。overlap 让相邻 chunk 保留一部分重叠文本，降低语义断裂带来的召回问题。
```

## 8. PgVectorStore 怎么讲

对应代码：

```text
src/main/java/com/example/ragknowledgeassistant/rag/Store/PgVectorStore.java
src/main/java/com/example/ragknowledgeassistant/rag/Store/PgVectorWriter.java
```

它封装了三类能力：

```text
add                 分批写入
deleteByIds         按 ID 删除
deleteByFilter      按 metadata 过滤删除
search              相似度检索
```

写入时做了：

```text
每 32 条一批
每批最多重试 3 次
退避时间 1s -> 2s -> 4s
记录总条数、成功数、失败数和耗时
```

面试表达：

```text
我没有直接在业务层调用 VectorStore，而是封装了 RagVectorStore。写入时按 32 条分批，避免大文档一次性触发大量 embedding 调用；同时用 Spring Retry 给每批写入加重试和退避，减少网络波动或模型服务短暂异常带来的失败。
```

## 9. 问答链路

入口：

```text
POST /api/chat
```

对应代码：

```text
RagAskController.chat
-> RagAskService.chat
-> DocumentRetriever.retriever
-> ContextBuilder.builder
-> RagAnswerer.builder
-> CitationExtractor.builder
```

每一层职责：

```text
DocumentRetriever   构造 SearchRequest，按 kb_id 和 file_type 过滤
ContextBuilder      把检索结果拼成给模型看的上下文
RagAnswerer         组装 system/user prompt 并调用模型
CitationExtractor   从回答里的 [0]、[1] 提取引用编号
```

你要重点掌握 `DocumentRetriever`：

```text
SearchRequest.builder()
    .query(question)
    .topK(topK)
    .similarityThreshold(threshold)
    .filterExpression("kb_id == '1' and file_type == 'pdf'")
```

这几个参数的意义：

```text
query                 用户问题
topK                  最多取几个相关片段
similarityThreshold   相似度低于阈值的不要
filterExpression      限制只查某个知识库、某种文件
```

## 10. Prompt 怎么讲

对应代码：

```text
RagAnswerer
```

Prompt 分两部分：

```text
system：告诉模型规则，例如只能根据上下文回答、不能编造、没有答案就说明无法回答
user：放入检索出来的 context 和用户问题
```

面试表达：

```text
RAG 的关键不是直接把用户问题发给大模型，而是先检索相关片段，再把上下文、问题和回答规则一起放进 prompt。system prompt 约束模型不要编造，user prompt 提供本轮问题和可参考资料。
```

## 11. 引用来源怎么讲

对应代码：

```text
ContextBuilder
CitationExtractor
RagSourceResponse
```

流程是：

```text
1. 检索结果按 [0]、[1]、[2] 编号
2. Prompt 要求模型回答时标注引用编号
3. CitationExtractor 从答案里提取 [数字]
4. 根据编号回到 sourceList 找到文件名、页码、原文片段
```

这里你要知道一个限制：

```text
引用准确性依赖模型是否按要求输出 [0] 这种格式。
```

后续增强方向：

```text
可以不完全依赖模型输出，而是默认返回 TopK 来源，或者在前端同时展示命中的片段。
```

## 12. 怎么手动跑通

先启动 PostgreSQL，并确保 pgvector 可用。

然后启动项目：

```bash
./mvnw.cmd spring-boot:run
```

第一步，创建知识库：

```http
POST /knowledge-bases
Content-Type: application/json

{
  "name": "Java 面试资料库",
  "description": "存放 Java、Spring、MySQL 面试资料"
}
```

第二步，上传文档：

```http
POST /knowledge-bases/1/documents
Content-Type: multipart/form-data

file = 你的 PDF 或 txt 文件
```

上传成功后，观察返回的 `status`：

```text
VECTORIZED             表示已经完成向量化
VECTORIZATION_FAILED   表示解析、切分、embedding 或 pgvector 写入失败
```

第三步，提问：

```http
POST /api/chat
Content-Type: application/json

{
  "question": "这份资料里 Spring Bean 生命周期是什么？",
  "kdId": "1",
  "fileType": "pdf",
  "topK": 5,
  "similarityThreshold": 0.7
}
```

你要检查：

```text
message      是否基于资料回答
sourceList   是否返回文件名、页码、片段
```

## 13. 你学习这个项目的顺序

不要从大模型 API 开始看。按这个顺序：

```text
第 1 天：KnowledgeBaseController + KnowledgeBaseService
第 2 天：DocumentManagementController + DocumentManagementService
第 3 天：DocumentVectorizationService
第 4 天：ParserFactory + 各 Parser
第 5 天：Cleaner + CustomSplitter
第 6 天：PgVectorStore + PgVectorWriter
第 7 天：RagAskService + DocumentRetriever + ContextBuilder + RagAnswerer + CitationExtractor
```

每一天只回答一个问题：

```text
今天看的这条链路，从入口到出口经过了哪些类？每个类只负责什么？
```

## 14. 面试版讲法

项目一句话：

```text
这是一个基于 Spring AI 和 pgvector 的企业知识库 RAG 问答系统，支持文档上传、自动向量化、按知识库检索问答和引用来源返回。
```

核心流程：

```text
用户上传 PDF/TXT/Markdown 等文档后，系统先保存文件和文档记录，再通过 ParserFactory 解析为 Spring AI Document，经过文本清洗和 chunk 切分后，调用 VectorStore 写入 pgvector。用户提问时，系统根据问题做向量检索，通过 topK 和相似度阈值筛选片段，再把检索结果组装成上下文交给大模型回答，并返回引用来源。
```

你负责的重点：

```text
我主要补齐了文档向量化闭环、metadata 规范、pgvector 分批写入和 RAG 问答拆分。重点是把原来分散在测试和工具类里的解析、清洗、切分、入库流程收口成 DocumentVectorizationService，让上传和重新向量化都能复用同一条链路。
```

难点：

```text
第一个难点是 metadata 一致性，因为检索过滤、引用来源、重新向量化删除旧向量都依赖 metadata。第二个难点是大文档入库稳定性，所以我在向量写入层做了分批、重试和日志。第三个难点是 RAG 回答不能编造，所以 prompt 里明确要求只能基于上下文回答，并通过引用编号返回来源。
```

## 15. 你还可以继续补强的点

现在项目已经补入了六个更适合写进简历的增强点：

```text
1. 异步向量化任务
2. RAG + SSE 流式回答
3. 检索质量评测
4. 扩大召回 + 关键词规则混合检索
5. 规则 rerank 重排序
6. 引用来源增强
```

### 15.1 异步向量化任务

相关代码：

```text
DocumentManagementService
DocumentVectorizationTaskExecutor
DocumentVectorizationService
```

现在上传文档后，接口不会同步等待完整向量化结束，而是：

```text
保存文件
-> 保存文档记录，状态为 PENDING_VECTORIZATION
-> 提交 @Async 后台任务
-> 后台任务执行时改为 PROCESSING_VECTORIZATION
-> 成功改为 VECTORIZED
-> 失败改为 VECTORIZATION_FAILED
```

面试表达：

```text
文档解析、切分、embedding 和 pgvector 写入都是长耗时任务，所以我没有让上传接口同步阻塞等待，而是用 @Async 把向量化拆成后台任务，并通过文档状态字段让前端轮询查看处理进度。
```

### 15.2 RAG + SSE 流式回答

新增接口：

```text
POST /api/chat/stream
```

它和普通 RAG 问答的区别是：

```text
普通接口：模型生成完一次性返回
流式接口：先完成检索和 Prompt 组装，然后模型边生成边返回
```

请求示例：

```json
{
  "question": "Spring Bean 生命周期是什么？",
  "kdId": "1",
  "fileType": "pdf",
  "topK": 5,
  "similarityThreshold": 0.7,
  "stream": true
}
```

面试表达：

```text
我把 RAG 检索链路和 SSE 响应结合起来，先检索知识库并组装上下文，再调用 ChatClient 的 stream 输出，让前端能更快看到首字响应。流结束后追加本次参考来源摘要。
```

### 15.3 检索质量评测

新增接口：

```text
POST /api/chat/evaluate
```

请求示例：

```json
{
  "kdId": "1",
  "fileType": "pdf",
  "topK": 5,
  "similarityThreshold": 0.7,
  "questions": [
    {
      "question": "Spring Bean 生命周期是什么？",
      "expectedKeywords": ["实例化", "初始化"]
    },
    {
      "question": "什么是 MVCC？",
      "expectedKeywords": ["事务", "版本"]
    }
  ]
}
```

返回里会有：

```text
total          总问题数
hitCount       命中数
hitRate        命中率
totalElapsedMs 总耗时
items          每个问题的检索结果、耗时、是否命中
```

这里的命中规则是：检索出来的来源片段中包含该题配置的 expectedKeywords。

面试表达：

```text
我没有只停留在能问答，而是做了一个轻量评测接口。通过给每个问题配置期望关键词，统计不同 topK 和 similarityThreshold 下的命中率和耗时，用数据辅助调整检索参数。
```

### 15.4 混合检索和规则 rerank

相关代码：

```text
DocumentRetriever
DocumentReranker
```

当前实现不是完整 BM25，而是一个轻量版混合检索策略：

```text
1. 向量检索时扩大候选数量，例如 topK=5 时先召回最多 20 条
2. 对候选片段做关键词规则打分
3. 文件名命中关键词加分
4. 正文命中关键词加分
5. 按 rerank_score 重排后取最终 topK
```

这样做的价值：

```text
向量检索擅长语义相似
关键词规则更容易命中专有名词
扩大召回 + 规则重排可以在不引入复杂中间件的情况下提升稳定性
```

面试表达：

```text
我做了一个轻量混合检索方案。先用 pgvector 扩大向量召回范围，再基于问题关键词、chunk 正文和文件名匹配情况做规则 rerank，最后取前 topK 片段进入 Prompt。这样能缓解专有名词只靠向量相似度召回不稳定的问题。
```

### 15.5 引用来源增强

之前的逻辑是：模型回答里出现 `[0]`，后端才返回对应 source。

现在增强为：

```text
无论模型是否严格输出引用编号，后端都会返回本次 TopK 来源
如果模型输出了 [0]、[1]，对应 source 的 cited=true
如果模型没有输出引用编号，source 仍然作为 related 参考来源返回
```

这样前端不会因为模型格式不稳定而完全没有来源。

面试表达：

```text
引用来源不能完全依赖模型是否按格式输出，所以我把来源列表和 cited 标记分开处理。后端始终返回本次检索命中的 TopK 片段，模型实际引用到的片段标记为 cited=true，其余作为 related 来源，提升结果可解释性。
```

## 16. 后续继续补强方向

现在最值得继续做的不是加很多新名词，而是补验证数据：

```text
1. 准备 3 个测试文档
2. 准备 20 个问题
3. 记录不同 topK、threshold 下的命中情况
4. 记录上传向量化耗时、chunk 数量、失败原因
5. 记录一次完整 Postman 演示截图
```

如果要进一步增强，可以做：

```text
真正的 PostgreSQL 全文检索 + pgvector 双路召回
接入 rerank 模型
异步任务线程池参数和队列容量配置
知识库删除时同步删除向量
知识库删除时同步删除向量
```

先把当前闭环跑熟，再做这些增强。
