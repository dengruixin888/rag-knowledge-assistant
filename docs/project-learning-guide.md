# RAG Knowledge Assistant 上手文档

## 1. 这份文档是干什么的

这份文档不是讲“所有代码细节”，而是帮你解决一个更现实的问题：

- 现在仓库里已经有了几块功能
- 你想开始熟悉它们
- 但不知道应该先看哪里、怎么看、怎么看才不会乱

所以这份文档的目标是：

1. 先帮你建立项目地图
2. 再告诉你每个模块的职责
3. 最后给你一个实际可执行的学习顺序

如果你是第一次接触这个项目，建议你不要从某个类开始死磕，而是先把这份文档通读一遍。

---

## 2. 这个项目现在可以分成哪几块

目前这个项目可以先粗略分成 4 块：

1. 知识库管理
2. 文档管理
3. 问答管理
4. RAG 相关能力（你后面自己实现和学习）

你现在最适合先熟悉前 3 块，因为这 3 块已经是相对完整的“管理层”和“业务层”能力。

### 2.1 知识库管理

它负责管理“知识库”这个对象本身。

你可以把知识库理解成一个大文件夹或者一个容器：

- 先创建知识库
- 再往这个知识库里上传文档
- 后续 RAG 检索时，也会围绕这个知识库展开

它现在支持：

- 创建知识库
- 查询单个知识库
- 查询知识库列表
- 删除知识库

关键文件：

- [KnowledgeBaseController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/controller/KnowledgeBaseController.java>)
- [KnowledgeBaseService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/service/KnowledgeBaseService.java>)
- [JdbcKnowledgeBaseRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/repository/JdbcKnowledgeBaseRepository.java>)

### 2.2 文档管理

它负责管理“知识库下面的文档”。

当前实现的是“文档元数据管理 + 本地文件保存 + 状态记录”，还没有真正执行向量化。

它现在支持：

- 上传文档
- 查询文档列表
- 查看文档状态
- 删除文档
- 重新向量化（当前是重新排队/重置状态，不是真正执行向量化）

关键文件：

- [DocumentManagementController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/controller/DocumentManagementController.java>)
- [DocumentManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/service/DocumentManagementService.java>)
- [JdbcKnowledgeDocumentRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/repository/JdbcKnowledgeDocumentRepository.java>)
- [LocalDocumentStorageService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/storage/LocalDocumentStorageService.java>)

### 2.3 问答管理

它负责管理“会话”和“消息”。

注意：
这里是普通多轮聊天管理，不是 RAG 问答。

也就是说，它现在做的是：

- 创建会话
- 保存用户消息
- 调用大模型回答
- 保存助手消息
- 查询历史消息

它不会主动去查知识库，不会做向量检索。

关键文件：

- [ChatManagementController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/controller/ChatManagementController.java>)
- [ChatManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/service/ChatManagementService.java>)
- [OpenAiChatGateway.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/gateway/OpenAiChatGateway.java>)
- [JdbcChatSessionRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/repository/JdbcChatSessionRepository.java>)
- [JdbcChatMessageRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/repository/JdbcChatMessageRepository.java>)

### 2.4 RAG 相关能力

这部分是你后面自己要重点学习和实现的。

当前仓库里已经有一些 RAG 相关雏形，比如：

- [ParserController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java>)
- [ParserFactory.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java>)
- [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>)

但是你现在先不要急着扎进这块，不然很容易一上来就被“解析 + 切块 + embedding + 向量库 + prompt”一起淹没。

更好的做法是：

1. 先熟悉管理模块
2. 再回头看 RAG 链路

---

## 3. 这个项目的分层应该怎么理解

这是你最需要先建立的一个脑图。

项目里现在基本是按下面几层来写的：

1. `Controller`
2. `Service`
3. `Repository`
4. `Model / DTO / Exception`

### 3.1 Controller 层

作用：接 HTTP 请求，把请求转给业务层。

你可以把它理解成“接口门口”。

比如：

- 前端发请求创建知识库
- 请求先到 `KnowledgeBaseController`
- Controller 再调用 `KnowledgeBaseService`

它不应该负责复杂业务，也不应该直接写 SQL。

### 3.2 Service 层

作用：处理业务规则。

你可以把它理解成“真正做决定的人”。

比如：

- 删除知识库前，要先检查下面还有没有文档
- 上传文档前，要先检查知识库是否存在
- 提问前，要先检查会话是否存在

这些都属于业务规则，应该放在 Service。

### 3.3 Repository 层

作用：和数据库直接打交道。

你可以把它理解成“专门负责执行 SQL 的层”。

比如：

- `SELECT`
- `INSERT`
- `DELETE`
- `UPDATE`

都应该在 Repository 里完成。

### 3.4 DTO / Model / Exception

这三个是你阅读时很容易混掉的地方。

#### DTO

DTO 是“接口输入输出对象”。

比如：

- `CreateKnowledgeBaseRequest`
- `DocumentResponse`
- `ChatAnswerResponse`

这些对象是给接口层收发数据用的。

#### Model

Model 更接近“数据库中的对象”或者“业务中的对象”。

比如：

- `KnowledgeBase`
- `KnowledgeDocument`
- `ChatSession`
- `ChatMessage`

这些更像数据库里一条记录在 Java 里的样子。

#### Exception

Exception 是自定义异常。

作用是把“特殊错误情况”单独表达出来。

比如：

- `KnowledgeBaseNotFoundException`
- `DocumentNotFoundException`
- `ChatSessionNotFoundException`

这样代码可读性会更高，也方便统一处理错误返回。

---

## 4. 你应该按什么顺序看代码

这是最重要的一部分。

### 第一步：先看 Controller，搞清楚“它对外提供了哪些能力”

建议按这个顺序看：

1. [KnowledgeBaseController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/controller/KnowledgeBaseController.java>)
2. [DocumentManagementController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/controller/DocumentManagementController.java>)
3. [ChatManagementController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/controller/ChatManagementController.java>)

你看 Controller 的时候，不要先钻实现细节，只回答这几个问题：

1. 这个类暴露了哪些接口？
2. 每个接口的 URL 是什么？
3. 每个接口收什么参数？
4. 每个接口返回什么？

如果你能回答这 4 个问题，说明你已经知道“这个模块对外到底能做什么”了。

### 第二步：再看 Service，搞清楚“业务规则是什么”

接着看：

1. [KnowledgeBaseService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/service/KnowledgeBaseService.java>)
2. [DocumentManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/service/DocumentManagementService.java>)
3. [ChatManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/service/ChatManagementService.java>)

看 Service 时，你重点回答：

1. 这个接口背后到底做了几步？
2. 每一步为什么需要？
3. 它依赖了哪些 Repository 或别的组件？
4. 出错时会抛什么异常？

### 第三步：再看 Repository，搞清楚“数据到底存哪了”

接着看：

1. [JdbcKnowledgeBaseRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/repository/JdbcKnowledgeBaseRepository.java>)
2. [JdbcKnowledgeDocumentRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/repository/JdbcKnowledgeDocumentRepository.java>)
3. [JdbcChatSessionRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/repository/JdbcChatSessionRepository.java>)
4. [JdbcChatMessageRepository.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/repository/JdbcChatMessageRepository.java>)

你看 Repository 时，重点回答：

1. 它操作的是哪张表？
2. 插入了哪些字段？
3. 查询条件是什么？
4. 排序方式是什么？

### 第四步：最后看 `schema.sql`，把“Java 对象”和“数据库表”一一对应起来

关键文件：

- [schema.sql](</E:/AI Student Project/src/main/resources/schema.sql>)

你要做的是建立映射关系，比如：

- `KnowledgeBase` 对应 `knowledge_base`
- `KnowledgeDocument` 对应 `knowledge_document`
- `ChatSession` 对应 `chat_session`
- `ChatMessage` 对应 `chat_message`

当你能把 Java 对象和数据库表一一对应起来时，你对项目的理解就会稳很多。

---

## 5. 每个模块你要真正搞懂什么

### 5.1 学知识库管理时，你要搞懂

1. 什么是知识库
2. 为什么知识库要单独建表
3. 为什么删除知识库前要检查是否还有文档
4. 为什么名称要做唯一约束

你如果能回答这几个问题，就说明你不是只会看代码，而是知道设计原因。

### 5.2 学文档管理时，你要搞懂

1. 上传文档时，为什么既要存文件，又要存数据库记录
2. `originalFileName` 和 `storedFileName` 的区别是什么
3. 为什么文档要有状态字段
4. 为什么“重新向量化”这次只是改状态，不直接做向量化

这 4 个问题其实已经是在为你后面接 RAG 链路做铺垫了。

### 5.3 学问答管理时，你要搞懂

1. 什么是会话
2. 什么是消息
3. 为什么会话和消息要拆成两张表
4. 普通提问和流式回答的差别是什么
5. 为什么流式回答要等流结束后再把完整助手消息入库

你如果把这几个点想明白，后面再做“会话 + RAG”结合时会轻松很多。

---

## 6. 你可以怎么自己动手验证

只看代码很容易“以为自己懂了”，但其实没真正理解。

更好的方式是边看边验证。

### 6.1 验证知识库管理

你可以用 Postman 或 Apifox 试：

#### 创建知识库

`POST /knowledge-bases`

```json
{
  "name": "Java 学习资料库",
  "description": "用于存放 Java、Spring、MySQL 相关资料"
}
```

#### 查列表

`GET /knowledge-bases`

#### 查单个知识库

`GET /knowledge-bases/1`

#### 删除知识库

`DELETE /knowledge-bases/1`

你要观察的是：

- 返回值长什么样
- 名称重复时会报什么错
- 删除不存在的知识库会报什么错

### 6.2 验证文档管理

先确保已经有知识库。

然后测试：

#### 上传文档

`POST /knowledge-bases/{knowledgeBaseId}/documents`

表单参数：

- `file`: 选择一个 pdf 或 txt 文件

#### 查文档列表

`GET /knowledge-bases/{knowledgeBaseId}/documents`

#### 查文档状态

`GET /documents/{documentId}/status`

#### 删除文档

`DELETE /documents/{documentId}`

#### 重新向量化

`POST /documents/{documentId}/revectorize`

你要观察的是：

- 文件有没有落到 `storage/documents` 目录
- 数据库里有没有写入 `knowledge_document`
- 重新向量化后状态和请求次数有没有变化

### 6.3 验证问答管理

#### 创建会话

`POST /chat-sessions`

```json
{
  "title": "Java 学习会话",
  "systemPrompt": "你是一个耐心的 Java 学习助教"
}
```

#### 普通提问

`POST /chat-sessions/{sessionId}/messages`

```json
{
  "message": "什么是 Java 的多态？"
}
```

#### 历史消息

`GET /chat-sessions/{sessionId}/messages`

#### 流式回答

`POST /chat-sessions/{sessionId}/messages/stream`

```json
{
  "message": "请继续解释并举个例子"
}
```

你要观察的是：

- `chat_session` 表有没有记录
- `chat_message` 表有没有把用户和助手消息都存下来
- 普通提问和流式提问最后是否都能落库

---

## 7. 你接下来最推荐的学习顺序

如果你问我“我现在到底应该怎么学”，我会建议你按下面顺序来：

### 第 1 天：只看知识库管理

目标：

- 看懂 Controller
- 看懂 Service
- 看懂 `knowledge_base` 表

只回答一个问题：

“知识库这个对象在项目里是怎么被创建、查询、删除的？”

### 第 2 天：看文档管理

目标：

- 看懂上传流程
- 看懂为什么要存文件 + 存元数据
- 看懂文档状态字段

只回答一个问题：

“一个文档从上传到记录状态，这条链路是怎么走的？”

### 第 3 天：看问答管理

目标：

- 看懂会话和消息的关系
- 看懂普通提问流程
- 看懂流式回答流程

只回答一个问题：

“一轮聊天从请求进来到消息落库，中间都发生了什么？”

### 第 4 天：再回头看 RAG 雏形

这时候再去看：

- [ParserController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java>)
- [ParserFactory.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java>)
- [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>)

你会轻松很多，因为你已经有了：

- 知识库容器
- 文档对象
- 会话对象
- 消息对象

这时候 RAG 就不再是“凭空出现的一堆技术名词”，而是被你放进已有项目结构里理解。

---

## 8. 你看代码时最容易卡住的地方

### 8.1 不要一上来就纠结 Spring 注解背后的底层原理

比如：

- `@RestController`
- `@Service`
- `@Repository`
- `@RequestMapping`

你现在第一阶段只需要知道“它们起什么作用”，不用一开始就深挖 Spring IOC/AOP/DispatcherServlet 全套底层。

### 8.2 不要一上来就看 SQL 和大模型调用混在一起的类

比如旧的 [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>)，它会让你同时看到：

- 向量检索
- prompt 拼接
- 引用处理
- 返回组装

这对刚开始熟悉项目的人来说太重了。

你应该先看我们后来拆出来的几个管理模块。

### 8.3 不要边看边改太多

前几天最好的方式不是“疯狂重构”，而是：

1. 先读
2. 先跑接口
3. 先打日志
4. 先画流程图

等你真的明白这块在干嘛了，再动手改。

---

## 9. 一个非常实用的学习方法

你可以对每个接口都做一件事：

### 用一句话描述这个接口

比如：

- 创建知识库：往 `knowledge_base` 表里插入一条知识库记录
- 上传文档：把文件存到本地，并往 `knowledge_document` 表写一条待向量化记录
- 普通提问：先存用户消息，再调模型，再存助手消息

如果你能把每个接口都用一句话说清楚，说明你已经理解了 70%。

### 再用“三步法”拆解它

比如“上传文档”：

1. 检查知识库存在
2. 保存文件
3. 保存文档元数据

比如“普通提问”：

1. 检查会话存在
2. 保存用户消息
3. 调模型并保存助手消息

这招非常适合小白，因为它能逼你从“看代码细节”转成“理解流程”。

---

## 10. 你现在最值得做的 3 个动作

如果你今天只能做 3 件事，我建议你做这 3 件：

1. 把 [KnowledgeBaseController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/controller/KnowledgeBaseController.java>)、[DocumentManagementController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/controller/DocumentManagementController.java>)、[ChatManagementController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/controller/ChatManagementController.java>) 全看一遍  
目标：搞清楚对外接口长什么样。

2. 把 [KnowledgeBaseService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/knowledgebase/service/KnowledgeBaseService.java>)、[DocumentManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/service/DocumentManagementService.java>)、[ChatManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/chatmanagement/service/ChatManagementService.java>) 全看一遍  
目标：搞清楚业务流程。

3. 打开 [schema.sql](</E:/AI Student Project/src/main/resources/schema.sql>)，把 4 张表和 4 个核心对象对应起来  
目标：搞清楚数据最终落在哪里。

---

## 11. 如果你学习时卡住了，怎么问我最有效

你后面可以直接这样问我：

### 方式 1：按文件问

“帮我讲 [DocumentManagementService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/documentmanagement/service/DocumentManagementService.java>)，按小白能听懂的方式，从上到下讲。”

### 方式 2：按流程问

“帮我讲上传文档这条链路，接口进来后每一步都发生了什么？”

### 方式 3：按概念问

“为什么文档管理里要同时有 `originalFileName` 和 `storedFileName`？”

### 方式 4：按调试问

“如果上传文档失败，我应该从哪几层开始排查？”

这种问法会比“帮我分析项目”更容易得到你真正需要的答案。

---

## 12. 最后给你的建议

你现在其实不缺“再多几个功能”，你缺的是：

- 把项目地图先建立起来
- 先弄懂已有结构
- 再决定下一步自己要实现什么

所以你接下来最好的节奏不是着急继续加代码，而是：

1. 先看这三个管理模块
2. 先自己画流程
3. 先自己试接口
4. 再回去攻 RAG

这样你后面写出来的 RAG 代码，才会自然地接到这个项目里，而不是像一块临时拼上的新功能。

---

## 13. 你自己写的 RAG 链路，应该怎么读

这一节专门讲你自己已经写出来的那条链路：

上传文档  
→ 文档解析  
→ 文本清洗  
→ 文档切分  
→ 元数据保存  
→ Embedding 向量化  
→ 向量库入库  
→ 用户提问  
→ 查询向量化  
→ 相似度检索  
→ TopK + 阈值过滤  
→ 组织上下文  
→ 拼接 Prompt  
→ 调用大模型  
→ SSE 流式回答  
→ 返回引用来源

但是你要先记住一个很关键的事实：

**这条链路在当前仓库里，已经有了大部分组件，但还没有被完全收口成一条统一、稳定的生产链路。**

换句话说：

- 有些步骤已经有代码
- 有些步骤已经在测试里手工串起来了
- 有些步骤只是组件已经写出来，但还没有真正挂到主流程

所以你学习这部分时，最好的方式不是把它当成“已经完工的一条链路”，而是把它当成“你自己已经搭好的 RAG 雏形”。

### 13.1 先把这条链路拆成两段来看

建议你先把它拆成两段：

#### 第一段：文档入库链路

也就是：

上传文档  
→ 解析  
→ 清洗  
→ 切分  
→ 元数据处理  
→ 向量化  
→ 向量库入库

#### 第二段：检索问答链路

也就是：

用户提问  
→ 查向量库  
→ 相似度检索  
→ 过滤  
→ 组织上下文  
→ 拼 Prompt  
→ 调大模型  
→ 返回回答和引用

你不要一上来把这两段混在一起看，不然非常容易乱。

---

## 14. 文档入库链路：你当前代码对应关系

这一段建议你重点看：

- [ParserController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java>)
- [ParserFactory.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java>)
- [PdfParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/PdfParser.java>)
- [TextParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/TextParser.java>)
- [MyPDFReader.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyPDFReader.java>)
- [PdfDocumentCleaner.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Cleaner/PdfDocumentCleaner.java>)
- [CustomSplitter.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Splitter/CustomSplitter.java>)
- [MyTokenTextSplitter.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Splitter/MyTokenTextSplitter.java>)
- [EmbeddingDocument.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java>)
- [CustomEmbedding.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/CustomEmbedding.java>)
- [pgVectorStore.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Store/pgVectorStore.java>)
- [EmbeddingDocumentTest.java](</E:/AI Student Project/src/test/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocumentTest.java>)

### 14.1 上传文档

当前入口类：

- [ParserController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java>)

你现在写的上传入口是：

- `POST /parser/upload`

它接收：

- `MultipartFile file`
- `kbId`
- `documentId`

**当前现状：**

这个接口现在只做了“接收文件并调用解析工厂”。

也就是说，它目前还没有继续自动往后走到：

- 清洗
- 切分
- 向量化
- 入库

所以你现在读这段代码时，要知道它只是“文档上传 + 触发解析”的入口，不是完整的上传入库接口。

### 14.2 文档解析

当前入口类：

- [ParserFactory.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java>)

它的作用是：

- 先根据文件后缀判断类型
- 再选择具体解析器

当前已经写了这些解析器：

- [PdfParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/PdfParser.java>)
- [TextParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/TextParser.java>)
- [TikaParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/TikaParser.java>)

它们的共同目标是：

把上传的文件转换成 `List<Document>`。

也就是说，你这里的“解析结果”不是字符串，不是文件对象，而是 Spring AI 的 `Document` 列表。

### 14.3 文本读取器

真正负责“把文件内容读出来”的，是这些 Reader：

- [MyPDFReader.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyPDFReader.java>)
- [MyTextReader.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyTextReader.java>)
- [MyTikaReader.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyTikaReader.java>)

你可以这样理解：

- `Parser` 决定“用哪种方式解析”
- `Reader` 负责“真正把内容读出来”

例如 PDF：

- `PdfParser`
- 调 `MyPDFReader`
- `MyPDFReader` 再调用 `PagePdfDocumentReader`

### 14.4 文本清洗

这一段对应：

- [PdfDocumentCleaner.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Cleaner/PdfDocumentCleaner.java>)

它做的事情主要是：

- 去掉不可见控制字符
- 统一换行
- 去掉行首行尾空格
- 压缩过多空行
- 压缩多余空格

也就是说，它不是“语义清洗”，而是“格式清洗”。

这一点你要分清：

- 它没有帮你理解文本
- 它只是把文本整理得更适合后面切分和向量化

### 14.5 文档切分

你当前写了两种切分方式：

1. [CustomSplitter.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Splitter/CustomSplitter.java>)
2. [MyTokenTextSplitter.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Splitter/MyTokenTextSplitter.java>)

#### `CustomSplitter`

这是你自己写的字符级切分逻辑。

特点：

- 自己控制 chunkSize
- 自己控制 overlap
- 逻辑更直观

#### `MyTokenTextSplitter`

这是基于 Spring AI 的 `TokenTextSplitter`。

特点：

- 更偏 token 维度
- 更接近真正做 embedding 时常见的切分方式

### 14.6 元数据保存

这一段在你当前代码里，主要是直接往 `Document.getMetadata()` 里写。

比如：

- 在 [PdfParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/PdfParser.java>) 里写：
  - `kbId`
  - `source_type`

- 在 [TextParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/TextParser.java>) 里写：
  - `kbId`
  - `documentId`
  - `filename`
  - `fileType`
  - `Page`

另外你还单独写了一个：

- [MyMetadataEnricher.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Splitter/MyMetadataEnricher.java>)

这个类的设计意图是：

- 用模型自动提取关键词
- 把关键词也当成元数据补到文档上

**当前现状：**

这个类已经写了，但当前主流程里还没有真正接进去。

所以它属于“设计好的增强组件”，不是“当前已经接通的主链路步骤”。

### 14.7 Embedding 向量化

这一段主要对应：

- [EmbeddingDocument.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java>)
- [CustomEmbedding.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/CustomEmbedding.java>)

你这里其实写了两种思路：

#### 第一种：直接调 `VectorStore.add(documents)`

这个在 [EmbeddingDocument.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java>) 里已经在用。

含义是：

- 直接把 `Document` 交给 `VectorStore`
- 让底层向量存储组件自己去处理 embedding 和入库

#### 第二种：先自己生成 embedding，再塞进 metadata

这个在 [CustomEmbedding.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/CustomEmbedding.java>) 里。

它做的是：

1. 从每个 `Document` 里取 embedding 内容
2. 调 `EmbeddingModel.embed(...)`
3. 把返回的向量塞进 `document.metadata["embedding"]`

**当前现状：**

`CustomEmbedding` 已经写出来了，但是在 [EmbeddingDocument.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java>) 里，这一段还注释着，没有真正接入。

也就是说：

- 当前主链路更接近“直接依赖 VectorStore 的 embedding 能力”
- 不是“你自己显式生成向量后再入库”

### 14.8 向量库入库

这一步当前主要对应：

- [EmbeddingDocument.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java>)
- [pgVectorStore.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Store/pgVectorStore.java>)

本质动作就是：

- `vectorStore.add(documents)`

也就是说，前面的 `Document` 列表最后会进入 pgvector。

### 14.9 这一段当前真正被串起来了吗

这个问题非常关键。

答案是：

**已经有“可手工串起来”的链路，但没有统一封装成一个正式接口。**

最能说明这一点的是测试：

- [EmbeddingDocumentTest.java](</E:/AI Student Project/src/test/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocumentTest.java>)

你在测试里手工串了这条流程：

1. `parserFactory.documents(...)`
2. `customcleaner.cleaner(...)`
3. `customSplitter.DocumentSplitter(...)`
4. `embeddingDocument.add(...)`

这说明：

**你脑子里的这条文档入库链路，其实已经在测试代码里被表达出来了。**

所以你学习这一段时，最值得看的不是 Controller，而是这个测试。

因为这个测试最接近你心里想要的完整入库流程。

---

## 15. 检索问答链路：你当前代码对应关系

这一段建议你重点看：

- [ChatController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ChatController.java>)
- [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>)
- [RagChatRequest.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Requeste/RagChatRequest.java>)
- [ChatResponse.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Response/ChatResponse.java>)
- [Source.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Source.java>)
- [StreamAiController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/StreamAiController.java>)

### 15.1 用户提问

当前你打算让用户提问走的是：

- [ChatController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ChatController.java>)

它接收：

- [RagChatRequest.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Requeste/RagChatRequest.java>)

这里面你设计了这些字段：

- `question`
- `kdId`
- `conversationId`
- `topK`
- `similarityThreshold`
- `stream`

这说明你的设计意图其实已经很明确了：

- 用户提问时，不只是发一句话
- 还会带知识库、检索数量、相似度阈值、是否流式等控制参数

### 15.2 查询向量化 / 相似度检索

这一步在 [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>) 里。

你当前的核心代码思路是：

1. 根据用户问题构造 `SearchRequest`
2. 调 `vectorStore.similaritySearch(searchRequest)`
3. 拿到相似文档列表

这就是你的“向量检索入口”。

### 15.3 TopK + 阈值过滤

也在 [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>) 里。

你现在写的是：

- `topK(5)`
- `similarityThreshold(0.75)`
- `filterExpression("type == 'pdf'")`

它的设计意图分别是：

- `topK(5)`：最多取前 5 个相似片段
- `similarityThreshold(0.75)`：低于阈值的不拿
- `filterExpression(...)`：限制数据来源范围

这一段非常值得你以后重点优化，因为它会直接影响：

- 命中率
- 噪声片段比例
- 最终回答质量

### 15.4 组织上下文

这一段还是在 [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>) 里。

你当前的做法是：

1. 遍历相似检索结果
2. 取出每个 `Document` 的文本和 metadata
3. 拼成一个大 `context`
4. 同时组装一个 `sourceList`

这里的两个对象很关键：

- `context`：给模型看的
- `sourceList`：给前端返回引用用的

也就是说，你已经把“给模型的上下文”和“给前端展示的引用信息”这两个概念分开了，这个设计是对的。

### 15.5 拼接 Prompt

仍然在 [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>)。

你现在的思路是：

1. 先写 system prompt
2. 再把上下文和用户问题拼到 user prompt

也就是这类结构：

- system：告诉模型要遵守什么规则
- user：给上下文 + 用户问题

这其实就是标准 RAG Prompt 的基础形态。

### 15.6 调用大模型

这一步也是在 [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>) 里。

你调用的是：

- `chatClient.prompt()...call().content()`

也就是说：

- 非流式问答：你已经接了
- RAG 上下文问答：你已经接了一个雏形

### 15.7 SSE 流式回答

这一段对应：

- [StreamAiController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/StreamAiController.java>)

它现在做的是：

- 直接把用户消息送给模型
- 用 `.stream().content()` 返回 `Flux<String>`

**但你要注意：**

当前这个流式接口是“普通流式聊天”，不是“带 RAG 检索的流式回答”。

也就是说你现在仓库里存在两种回答能力：

1. `ChatService`：偏 RAG 问答雏形
2. `StreamAiController`：偏普通流式聊天

它们现在还没有被合并成一个“既检索又流式”的统一接口。

### 15.8 返回引用来源

这一段主要对应：

- [Source.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Source.java>)
- [ChatResponse.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Response/ChatResponse.java>)

你的设计意图是：

1. 让模型回答文本放在 `message`
2. 让引用来源放在 `sourceList`

也就是说，前端未来可以同时拿到：

- 回答内容
- 这个回答引用了哪些片段

这个方向是对的，而且很像真正企业知识库问答系统的输出结构。

---

## 16. 这条 RAG 链路当前最真实的状态

这一节非常重要。

如果我帮你用一句话总结当前状态，那就是：

**你已经把 RAG 所需的大多数关键组件都写出来了，但它们现在还分散在几个类和测试里，没有彻底收口成一个完整、稳定、统一的业务链路。**

更具体一点：

### 已经基本有了的部分

1. 上传入口有了
2. 文档解析器有了
3. PDF 清洗器有了
4. 切分器有了
5. 元数据写入思路有了
6. 向量化/向量库存储能力有了
7. 检索问答雏形有了
8. 流式回答能力有了
9. 引用返回结构有了

### 还没有完全收口的部分

1. 上传接口没有自动继续走清洗、切分、向量化、入库
2. 流式回答还没有和检索问答合并
3. metadata 命名还不统一
4. 某些增强组件写了但没接进去
5. 检索结果到引用映射这段还需要再打磨

所以你学习时，不要把它理解成“成品”，而是理解成：

**这是你自己已经搭好的 RAG 半成品骨架。**

而这恰恰很适合学习，因为你能看到每一块是怎么从想法变成代码的。

---

## 17. 你应该按什么顺序学这条 RAG 链路

这是我最建议你的顺序：

### 第一步：先看测试表达出来的链路

优先看：

- [EmbeddingDocumentTest.java](</E:/AI Student Project/src/test/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocumentTest.java>)
- [CustomSplitterTest.java](</E:/AI Student Project/src/test/java/com/example/ragknowledgeassistant/Splitter/CustomSplitterTest.java>)
- [MyTokenTextSplitterTest.java](</E:/AI Student Project/src/test/java/com/example/ragknowledgeassistant/Splitter/MyTokenTextSplitterTest.java>)

因为测试最直接体现了你脑中想要的顺序。

### 第二步：再看“文档入库链路”

顺序建议：

1. [ParserController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java>)
2. [ParserFactory.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java>)
3. [PdfParser.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Parser/PdfParser.java>)
4. [PdfDocumentCleaner.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Cleaner/PdfDocumentCleaner.java>)
5. [CustomSplitter.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Splitter/CustomSplitter.java>)
6. [EmbeddingDocument.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java>)

### 第三步：最后看“检索问答链路”

顺序建议：

1. [RagChatRequest.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Requeste/RagChatRequest.java>)
2. [ChatService.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java>)
3. [ChatResponse.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Response/ChatResponse.java>)
4. [Source.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/entity/Source.java>)
5. [StreamAiController.java](</E:/AI Student Project/src/main/java/com/example/ragknowledgeassistant/Controller/StreamAiController.java>)

---

## 18. 你现在看这条链路时，最值得问自己的问题

### 看文档入库链路时，问自己

1. 为什么解析结果要统一成 `Document`？
2. 为什么清洗要放在切分前？
3. 为什么切分后更适合向量化？
4. metadata 为什么不能乱命名？

### 看检索问答链路时，问自己

1. 为什么不是把整篇文档直接给模型？
2. 为什么要做 TopK？
3. 为什么要加相似度阈值？
4. 为什么回答之外还要返回引用来源？

如果你把这些问题都答出来，你对这条链路就不只是“看过”，而是真正理解了。
