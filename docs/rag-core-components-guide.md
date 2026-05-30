# RAG 核心组件学习文档

这份文档只讲你现在最需要啃下来的 10 个核心组件：

1. 文档解析
2. 文本清洗
3. 文档切分
4. Embedding
5. PGVector
6. TopK
7. 相似度阈值
8. Prompt 拼接
9. SSE 流式回答
10. 引用来源

这份文档故意不讲知识库管理、文档管理、会话管理这些外围 CRUD。你现在只需要盯住 RAG 主链路本身。

## 1. 先建立整体脑图

你现在仓库里的核心链路，可以先理解成下面这条路：

```mermaid
flowchart TD
    A["文档解析"] --> B["文本清洗"]
    B --> C["文档切分"]
    C --> D["Embedding 向量化"]
    D --> E["写入 PGVector"]
    E --> F["用户提问"]
    F --> G["相似度检索"]
    G --> H["TopK + 阈值过滤"]
    H --> I["组织上下文"]
    I --> J["Prompt 拼接"]
    J --> K["调用大模型"]
    K --> L["SSE 流式回答"]
    K --> M["返回引用来源"]
```

注意一件很重要的事：

- 你的项目里，这条链路的“零件”已经有不少了。
- 但是它们还没有被完全打磨成一个稳定、统一、生产可用的完整流程。
- 所以你读代码时，目标不是“它已经完美跑通了”，而是“作者原本想怎么把它串起来”。

---

## 2. 文档解析

### 2.1 这一层是干什么的

文档解析的作用很简单：

- 用户传进来的是文件，比如 PDF、TXT。
- 大模型和向量库吃不动“文件对象”。
- 所以第一步要先把文件解析成文本。
- 在 Spring AI 里，这些文本通常会被包装成 `Document` 对象。

你可以把 `Document` 暂时理解成：

- `text`：这一段文本内容
- `metadata`：这段文本附带的信息，比如来自哪个文件、哪一页、哪个知识库

### 2.2 你项目里对应的代码

- `src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/PdfParser.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/TextParser.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/TikaParser.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyPDFReader.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyTextReader.java`
- `src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyTikaReader.java`

### 2.3 现在的执行思路

现在这部分大概是这样跑的：

1. `ParserController.upload(...)` 接收上传文件。
2. 它调用 `parserFactory.documents(file, kbId, documentId)`。
3. `ParserFactory` 先看文件后缀。
4. 再决定走 `PdfParser`、`TextParser` 或 `TikaParser`。
5. 具体的 Parser 再调用 Reader。
6. Reader 把文件读成 `List<Document>`。
7. Parser 再给每个 `Document` 补一些元数据。

### 2.4 每个类你该怎么理解

`ParserController`

- 这是入口。
- 它不负责真正解析。
- 它只是把文件交给工厂类。

`ParserFactory`

- 这是“分发器”。
- 它根据文件类型决定用哪种解析器。
- 这就是工厂模式在这里最朴素的用法。

`PdfParser`

- 负责 PDF 文件解析。
- 它内部调用 `MyPDFReader`。
- `MyPDFReader` 用的是 Spring AI 的 `PagePdfDocumentReader`。
- 这个 Reader 的特点是：通常按页读，所以常见结果是“一页一个 Document”。

`TextParser`

- 负责 TXT 文本解析。
- 它内部调用 `MyTextReader`。

`TikaParser`

- 这是通用兜底解析器。
- 它内部调用 `MyTikaReader`。
- `TikaDocumentReader` 的好处是支持面更广。

### 2.5 你现在读这一段代码时，重点盯什么

你先不要纠结所有细节，先只回答 3 个问题：

1. 文件是在哪里被转成 `List<Document>` 的？
2. 元数据是在哪里被塞进 `Document.metadata` 的？
3. 不同文件类型是在哪里分流的？

### 2.6 这段代码目前的真实状态

这部分“有骨架”，但还有明显没收口的地方：

- `ParserFactory` 的 `switch` 没有写 `break`，会发生穿透。
- `PdfParser` 里重复写了两次 `kbId`，但没有把 `documentId` 正常补进去。
- `TextParser` 和 `TikaParser` 写入的元数据 key 命名也不完全统一。
- `MyTextReader` 的方法签名比较奇怪，它表面接收参数，但还写了 `@Value(...)`，这一段后面你很适合自己重构一下。

所以你学习时，不要把这部分当成“已经完全正确的标准答案”，而要把它当成“已经能看出设计意图的第一版”。

---

## 3. 文本清洗

### 3.1 这一层是干什么的

不是所有解析出来的文本都能直接拿去切分和向量化。

文档原文里常见这些脏东西：

- 不可见控制字符
- 多余空格
- 多种换行风格混在一起
- 过多空行
- 空白页

如果不先清洗，后面切块和检索质量一般都会变差。

### 3.2 对应代码

- `src/main/java/com/example/ragknowledgeassistant/Cleaner/PdfDocumentCleaner.java`

### 3.3 它现在做了什么

`PdfDocumentCleaner.cleaner(...)` 会对每个 `Document` 做这些事：

1. 取出文本 `document.getText()`
2. 如果文本为空，直接跳过
3. 调用 `DocumentClear(...)` 清洗文本
4. 如果清洗后还是空，继续跳过
5. 用“清洗后的文本 + 原来的 metadata”重新创建一个新 `Document`
6. 返回新的 `List<Document>`

### 3.4 清洗规则你要看懂哪些

`DocumentClear(...)` 里现在主要做了这些规则：

- 去掉不可见控制字符
- 统一换行符
- 去掉每行首尾空格
- 把连续很多空行压成最多两个换行
- 把多个空格压成一个
- 最后 `trim()`

### 3.5 这一步为什么重要

因为后面不管是字符切分、token 切分，还是 embedding，基础输入都是这里清洗后的文本。

你可以把它理解成：

- 解析是“把文件读出来”
- 清洗是“把读出来的文本整理干净”

### 3.6 现在这段代码的状态

这部分已经很接近一个能用的小组件了。

你唯一要注意的是：

- 类名叫 `PdfDocumentCleaner`，但本质上做的是通用文本清洗。
- 也就是说，它以后未必只能服务 PDF。

---

## 4. 文档切分

### 4.1 这一层是干什么的

大模型和向量库一般不直接吃整篇长文。

原因很简单：

- 一篇文档太长
- 信息密度不均匀
- 检索时我们希望找到“最相关的片段”，不是整本书

所以要把文本切成很多小块，也就是 chunk。

### 4.2 对应代码

- `src/main/java/com/example/ragknowledgeassistant/Splitter/CustomSplitter.java`
- `src/main/java/com/example/ragknowledgeassistant/Splitter/MyTokenTextSplitter.java`
- `src/main/java/com/example/ragknowledgeassistant/Splitter/MyMetadataEnricher.java`
- `src/test/java/com/example/ragknowledgeassistant/Splitter/CustomSplitterTest.java`
- `src/test/java/com/example/ragknowledgeassistant/Splitter/MyTokenTextSplitterTest.java`

### 4.3 `CustomSplitter` 在做什么

`CustomSplitter.DocumentSplitter(documents, chunkSize, overlap)` 是手写切分器。

它的思路是：

1. 遍历每个 `Document`
2. 拿到它的整段文本
3. 按 `chunkSize` 切块
4. 相邻块之间保留 `overlap`
5. 每切出一块，就重新构造一个新的 `Document`

这里的两个关键参数你一定要懂：

- `chunkSize`：每块大概切多大
- `overlap`：相邻两块重叠多少

为什么要 overlap：

- 因为一句完整的话、一个完整的知识点，可能刚好卡在两个块之间
- 如果完全硬切，前后语义容易断掉

### 4.4 `MyTokenTextSplitter` 在做什么

这个类不是自己手写切字符串，而是直接用 Spring AI 的 `TokenTextSplitter`。

它现在配置了这些参数：

- `withChunkSize(300)`：每块大约 300 个 token
- `withMaxNumChunks(5)`：最多切 5 块
- `withKeepSeparator(true)`：尽量保留分隔符
- `withMinChunkSizeChars(200)`：块最少字符数
- `withMinChunkLengthToEmbed(10)`：太短的块不值得 embedding

这说明你已经在尝试从“按字符切分”过渡到“按 token 切分”。

这一步很重要，因为 embedding 模型和大模型真正感知的更接近 token，不是 Java 里的字符数。

### 4.5 `MyMetadataEnricher` 是干什么的

这个类是“切分后的增强件”。

它会调用 `KeywordMetadataEnricher`，让模型帮你补关键词元数据。

你可以把它理解成：

- 文本内容本来就有
- 现在再额外给每个 chunk 补一层“关键词标签”

这个组件不是最核心的必须项，但很适合作为你后面自己扩展 RAG 质量的实验点。

### 4.6 测试代码给了你什么线索

从测试类能看出，你原本想要的链路大概是：

1. 先解析
2. 再清洗
3. 再切分

尤其是：

- `CustomSplitterTest`
- `MyTokenTextSplitterTest`

这两个测试已经把“解析 -> 清洗 -> 切分”的顺序表达得很清楚了。

### 4.7 当前这段代码的状态

这部分已经很好地表达了“为什么要切分”，但实现上还有一些你后面可以自己优化的点：

- `CustomSplitter` 的 overlap 算法还比较粗糙。
- `MyTokenTextSplitter` 里留了一个 `ChunkSerialNumber(...)` 空方法，说明你原本还想给 chunk 编号。
- 元数据里目前还没有形成一套稳定统一的 chunk 编号规范。

而 chunk 编号这件事，后面会直接影响“引用来源”能不能返回得清楚。

---

## 5. Embedding

### 5.1 这一层是干什么的

embedding 的本质可以先用一句人话理解：

- 把“文字”变成“向量”

为什么要变成向量：

- 因为向量库没法直接拿自然语言做高效相似度计算
- 它更擅长比较“两个向量是不是靠近”

所以 embedding 是检索链路里的翻译器：

- 文本世界 -> 向量世界

### 5.2 对应代码

- `src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java`
- `src/main/java/com/example/ragknowledgeassistant/Embedding/CustomEmbedding.java`
- `src/test/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocumentTest.java`

### 5.3 `CustomEmbedding` 在做什么

`CustomEmbedding.embedding(...)` 的思路是：

1. 先把每个 `Document` 提取成适合 embedding 的文本
2. 调用 `EmbeddingModel.embed(textList)`
3. 得到 `List<float[]>`
4. 再把向量先塞回 `Document.metadata`

这说明你已经知道 embedding 的底层结果其实就是一个浮点数组。

### 5.4 `EmbeddingDocument` 在做什么

`EmbeddingDocument` 更像“投递器”。

它现在主要做的是：

- 直接调用 `vectorStore.add(documents)`

这一步的意思是：

- 把文档交给 Spring AI 的 `VectorStore`
- 由 `VectorStore` 负责后面的入库流程

### 5.5 这部分有一个很关键的认识

你现在代码里其实存在两种思路：

第一种思路：

- 先手动 embedding
- 再自己处理向量

第二种思路：

- 不自己显式处理向量细节
- 直接 `vectorStore.add(documents)`
- 让 Spring AI 帮你走 embedding + 入库

从你当前真正调用的测试代码看，实际更靠近第二种。

因为 `EmbeddingDocumentTest` 里真正跑的是：

1. 解析
2. 清洗
3. 切分
4. `embeddingDocument.add(documents2)`

也就是说，目前“最像主链路”的代码，并不是先调用 `CustomEmbedding.embedding(...)`，而是直接走 `VectorStore.add(...)`。

### 5.6 你学习这部分时，要真正搞懂什么

你至少要彻底想明白下面两个问题：

1. “我自己先 embed 一次” 和 “直接交给 VectorStore.add” 有什么区别？
2. 向量到底是我自己管，还是框架帮我管？

把这两个问题吃透，你后面接 PGVector 就不容易糊。

---

## 6. PGVector

### 6.1 这一层是干什么的

PGVector 是 PostgreSQL 的向量扩展。

你可以先把它理解成：

- 底层还是 PostgreSQL
- 但它多了一种“存向量、查相似向量”的能力

所以它在 RAG 里的角色是：

- 存 chunk 的向量
- 在用户提问时做相似度检索

### 6.2 对应代码和配置

- `src/main/java/com/example/ragknowledgeassistant/Store/pgVectorStore.java`
- `src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java`
- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`
- `src/main/resources/application.yml`

### 6.3 你项目里的配置是什么意思

`application.yml` 里已经有这些关键配置：

- `spring.ai.vectorstore.pgvector.initialize-schema: true`
- `index-type: hnsw`
- `distance-type: cosine_distance`
- `dimensions: 1024`

你先这样理解就够了：

- `initialize-schema: true`：Spring AI 会帮你初始化向量表结构
- `hnsw`：一种常见的向量近邻索引方式
- `cosine_distance`：用余弦距离算相似度
- `dimensions: 1024`：向量长度是 1024，这要和 embedding 模型产出的维度匹配

### 6.4 `pgVectorStore` 这个类在做什么

这个类很薄，几乎就是一个包装层：

- 注入 `VectorStore`
- 提供 `add(documents)` 方法

它本身没写复杂逻辑，但它表达了一个意图：

- 你想把“向量库操作”单独包一层

这是个不错的方向，因为后面你如果要换别的向量库，改动点会更集中。

### 6.5 在你的链路里，PGVector 现在承担两件事

第一件事：入库

- `vectorStore.add(documents)`

第二件事：检索

- `vectorStore.similaritySearch(searchRequest)`

所以你以后读 RAG 代码时，只要看见 `VectorStore`，脑子里就先自动翻译成：

- “这里不是普通数据库查询”
- “这里在做向量世界的存取”

---

## 7. TopK 和相似度阈值

### 7.1 这两个概念是干什么的

检索时，向量库不会只告诉你“有没有答案”，而是通常会返回“最像的几个片段”。

这里最关键的两个参数就是：

- `TopK`
- `similarityThreshold`

### 7.2 TopK 是什么

TopK 就是：

- 最多拿回前 K 个最相似的结果

比如：

- `topK = 5`
- 就代表最多返回 5 个最相似 chunk

### 7.3 相似度阈值是什么

相似度阈值就是：

- 相似度低于这个标准的结果，不要

比如：

- `similarityThreshold = 0.75`
- 那就表示相似度太低的片段会被过滤掉

### 7.4 对应代码

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`
- `src/main/java/com/example/ragknowledgeassistant/entity/Requeste/RagChatRequest.java`

### 7.5 现在代码里是怎么写的

`ChatService.chat(...)` 里写了：

```java
SearchRequest searchRequest = SearchRequest.builder()
        .query(ragChatRequest.getQuestion())
        .topK(5)
        .similarityThreshold(0.75)
        .filterExpression("type == 'pdf'")
        .build();
```

这表示当前检索策略是：

- 只搜和问题相关的向量
- 最多取 5 个
- 相似度阈值是 0.75
- 还额外加了一个过滤条件

### 7.6 这里有一个你必须注意的现实情况

`RagChatRequest` 里明明已经定义了：

- `topK`
- `similarityThreshold`

但 `ChatService` 里现在没有真正使用请求里传进来的值，而是写死成了：

- `topK(5)`
- `similarityThreshold(0.75)`

也就是说：

- 参数对象设计出来了
- 但业务逻辑还没完全接上

这就是非常典型的“骨架已搭好，但还没完全收口”的状态。

---

## 8. Prompt 拼接

### 8.1 这一层是干什么的

RAG 真正和“大模型回答”接上，不是直接把用户问题扔给模型就结束了。

中间最关键的一步是：

- 把检索到的上下文和用户问题一起拼成 Prompt

因为模型自己不会知道：

- 哪些检索片段是本轮该参考的
- 哪些规则必须遵守
- 没有答案时该怎么说

这些都要靠 Prompt 告诉它。

### 8.2 对应代码

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`
- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/gateway/OpenAiChatGateway.java`

### 8.3 你项目里现在有两种 Prompt 拼接思路

第一种是普通聊天思路：

- 在 `OpenAiChatGateway` 里，把历史消息拼成一段文本
- 再把“用户当前问题”拼到最后

这是“会话聊天”的 Prompt 组织方式。

第二种是 RAG 思路：

- 在 `ChatService` 里，先查出相似文档
- 再把这些文档内容组织成 `context`
- 再把 `context + 用户问题` 一起发给模型

这是“检索增强问答”的 Prompt 组织方式。

### 8.4 `ChatService` 里现在的 Prompt 设计意图

它的 `system` 提示词在表达这些规则：

- 你是企业知识库问答助手
- 只能根据给定上下文回答
- 上下文没有答案就明确说无法回答
- 不要编造
- 如果引用了上下文，要带引用编号

然后 `user` 提示词里再放：

- 上下文 `context`
- 用户问题 `question`

这就是一条最经典的 RAG Prompt 结构。

### 8.5 你现在读这一段时，要真正理解什么

你要搞懂的不是“这段字符串怎么写”，而是：

1. 为什么 system prompt 放规则
2. 为什么 user prompt 放上下文和问题
3. 为什么必须告诉模型“只能基于上下文回答”

这三个问题想通了，Prompt 拼接你就算入门了。

### 8.6 当前代码状态

这部分已经把意图写出来了，但实现还有几个明显不稳定点：

- `context` 组织字符串的写法现在比较乱，还没有真正整理成稳定模板。
- 取 metadata 时用到了 `fila_name`、`document_id`、`page_number`、`index` 这些 key，但前面解析和切分阶段并没有形成统一命名。
- `filterExpression("type == 'pdf'")` 用的字段名，也和前面 metadata 的命名并不一致。

所以你之后自己完善时，最先要做的事之一就是“统一 metadata 命名规范”。

---

## 9. SSE 流式回答

### 9.1 这一层是干什么的

普通回答是：

- 模型全部生成完
- 后端一次性返回

SSE 流式回答是：

- 模型生成一点
- 后端就立刻往前端推一点

这样用户会感觉：

- 回答更快开始出现
- 交互体验更像真实聊天

### 9.2 你项目里和流式回答有关的代码

- `src/main/java/com/example/ragknowledgeassistant/Controller/StreamAiController.java`
- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/controller/ChatManagementController.java`
- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/service/ChatManagementService.java`
- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/gateway/OpenAiChatGateway.java`

### 9.3 `StreamAiController` 在表达什么

这个类是一个最直接的流式示例：

1. 收到用户消息
2. `chatClient.prompt().user(message).stream().content()`
3. 返回 `Flux<String>`

这说明你已经知道 Spring AI 的流式调用基本写法。

### 9.4 现在哪段代码更像真正的 SSE 写法

更完整的是问答管理模块里的这条接口：

- `POST /chat-sessions/{sessionId}/messages/stream`

它明确写了：

- `produces = MediaType.TEXT_EVENT_STREAM_VALUE`

这就是标准 SSE 常见返回类型。

### 9.5 `ChatManagementService.streamAsk(...)` 很值得你学

这段代码做了 3 件非常像真实项目的事：

1. 先保存用户消息
2. 调模型流式返回 `Flux<String>`
3. 一边把流返回给前端，一边用 `StringBuilder` 把完整答案拼起来
4. 等流结束，再把完整助手回答存库

这段思路以后你做“RAG + 流式回答”时几乎可以直接借鉴。

### 9.6 你现在最该记住的一句话

你仓库里已经有“流式输出模型回答”的成熟写法了。

但它现在还是“普通聊天流式回答”，还不是“RAG 检索结果参与后的流式回答”。

所以你后面真正要做的，不是从 0 学 SSE，而是：

- 把 `ChatService` 的检索增强逻辑
- 嵌进 `ChatManagementService.streamAsk(...)` 这种流式模式里

---

## 10. 引用来源

### 10.1 这一层是干什么的

RAG 和普通聊天一个很重要的区别是：

- 它最好告诉用户“我这句话参考了哪段资料”

这就是引用来源。

引用来源的价值很大：

- 用户能核对答案
- 用户能回到原文继续看
- 系统的可信度更高

### 10.2 对应代码

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`
- `src/main/java/com/example/ragknowledgeassistant/entity/Source.java`
- `src/main/java/com/example/ragknowledgeassistant/entity/Response/ChatResponse.java`

### 10.3 你当前的设计思路是什么

`ChatService` 的意图是这样的：

1. 先把检索到的每个文档片段编号，比如 `[0]`、`[1]`
2. 再把这些编号和片段内容一起喂给模型
3. 要求模型回答时引用编号
4. 最后从模型答案里把引用编号解析出来
5. 再把对应的 `Source` 列表返回给前端

这个思路本身是对的，而且很像很多 RAG 系统的常见实现。

### 10.4 `Source` 这个类在表达什么

`Source` 里现在有这些字段：

- `serialNumber`
- `fileName`
- `pageNumber`
- `index`
- `context`

这几个字段连起来，目标就是告诉前端：

- 引用了第几个来源
- 来源文件名是什么
- 来自第几页
- 来自哪个 chunk
- 原始片段内容是什么

### 10.5 当前代码的真实状态

这里的设计意图很明确，但实现上还没完全闭环：

- 解析答案引用时，用的是 `\\d+`，这会把所有数字都抓出来，不一定只抓 `[1]`、`[2]` 这种引用编号。
- 组装 `Source` 时，`source.getIndex()` 这个字段本身前面并没有稳定赋值。
- 前面解析、切分阶段的 metadata 命名不统一，所以这里拿文件名、页码、chunk 编号时很容易对不上。

所以你后面真正落地引用来源时，要优先补齐两件事：

1. chunk 编号规范
2. metadata 命名规范

如果这两件事不统一，引用来源很容易“看起来有设计，实际返回不准”。

---

## 11. 现在这条链路在你仓库里到底串到了哪一步

如果只按“最接近真实主链路”的代码去看，你现在最像样的入库链路，其实已经在测试里露出来了：

- `src/test/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocumentTest.java`

它表达的是：

1. 上传文件
2. 文档解析
3. 文本清洗
4. 文档切分
5. 写入向量库

而检索问答链路则主要写在：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

它表达的是：

1. 用户提问
2. 相似度检索
3. TopK + 阈值过滤
4. 组织上下文
5. Prompt 拼接
6. 调用大模型
7. 解析引用来源

流式回答能力则已经写在：

- `StreamAiController`
- `chatmanagement` 模块

所以你当前项目的真实情况可以一句话总结成：

- 入库链路有测试骨架
- 检索问答链路有服务骨架
- SSE 流式能力有现成写法
- 但三者还没有被彻底揉成一个统一的 RAG 流式问答成品

---

## 12. 你接下来最推荐的阅读顺序

如果你现在准备正式熟悉这部分代码，我建议你按这个顺序看：

1. 先看 `EmbeddingDocumentTest`
2. 再看 `ParserFactory + PdfParser + MyPDFReader`
3. 再看 `PdfDocumentCleaner`
4. 再看 `CustomSplitter` 和 `MyTokenTextSplitter`
5. 再看 `EmbeddingDocument + CustomEmbedding + pgVectorStore`
6. 再看 `ChatService`
7. 最后看 `ChatManagementService.streamAsk` 和 `OpenAiChatGateway.streamAnswer`

为什么这样排：

- 因为测试代码最像“总流程”
- 先把入库链路看顺
- 再去看检索和回答
- 最后再理解流式输出

这样你不会一上来就被 `ChatService` 里的一堆概念淹没。

---

## 13. 你读这一部分代码时，最该盯住的 10 个问题

1. 文件是在哪里变成 `Document` 的？
2. metadata 是从哪一步开始补进去的？
3. 文本为什么一定要先清洗再切分？
4. chunk 为什么不能直接硬切，为什么要 overlap？
5. 为什么有“手写切分”和“token 切分”两种思路？
6. `vectorStore.add(documents)` 背后到底帮我做了什么？
7. PGVector 到底是在“存什么”和“查什么”？
8. `topK` 和 `similarityThreshold` 分别在控制什么？
9. Prompt 为什么必须同时包含“上下文 + 问题 + 规则”？
10. 引用来源为什么高度依赖 metadata 和 chunk 编号规范？

这 10 个问题你如果都能自己回答出来，你对这条核心链路就已经不是“看过”，而是“真的懂了”。
