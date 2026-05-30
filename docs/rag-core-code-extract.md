# RAG 核心组件代码摘录

这份文档不是讲解版，而是把你项目里和 RAG 核心链路最相关的代码，按组件分类摘到一份文档里，方便你集中阅读。

注意：

- 这里放的是“项目当前代码摘录”。
- 我没有在文档里偷偷修正逻辑问题。
- 所以你看到的代码，就是你仓库里现在这套链路真正长什么样。

---

## 1. 文档解析

### 1.1 入口 Controller

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Controller/ParserController.java`

```java
@Slf4j
@RestController
@RequestMapping("/parser")
public class ParserController {
    private ParserFactory parserFactory;

    public ParserController(ParserFactory parserFactory){
        this.parserFactory = parserFactory;
    }

    @PostMapping("/upload")
    public void upload(@RequestParam MultipartFile file, Long kbId, String documentId){

        List<Document> documentList = parserFactory.documents(file,kbId,documentId);
//        System.out.printf(documentList.toString());

        return;
    }
}
```

### 1.2 解析器工厂

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Parser/ParserFactory.java`

```java
@Service
public class ParserFactory {
    public List<Document> documents(MultipartFile file, Long kbId, String documentId){
        String type = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".")+1);
        List<Document>documents;
        switch (type){
            case "pdf":documents = new PdfParser().parser(file,kbId,documentId);
            case "txt":documents = new TextParser().parser(file,kbId,documentId);
            default: documents = new PdfParser().parser(file,kbId,documentId);
        }
        return documents;
    }
}
```

### 1.3 PDF 解析器

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Parser/PdfParser.java`

```java
public class PdfParser implements DocumentParser{
    @Override
    public Boolean isType(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        String type = fileName.substring(fileName.lastIndexOf(".")+1);

        if("pdf".equals(type)){
            return true;
        }
        return false;
    }

    @Override
    public List<Document> parser(MultipartFile file, Long kbId, String chunkId) {
        Resource resource = file.getResource();
        MyPDFReader myPDFReader = new MyPDFReader();
        List<Document> documents = myPDFReader.documentReader(resource);
        int i = 0;
        for(Document document:documents){
            document.getMetadata().put("kbId",kbId);
            document.getMetadata().put("kbId",kbId);
            document.getMetadata().put("source_type","pdf");
            i++;
        }
        return documents;
    }
}
```

### 1.4 PDF Reader

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Parser/Reader/MyPDFReader.java`

```java
@Service
public class MyPDFReader {
    public List<Document> documentReader(Resource resource){
        PagePdfDocumentReader DocumentReader = new PagePdfDocumentReader(
                resource,
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(
                                ExtractedTextFormatter.builder()
                                        .build()
                        )
                        .build()
        );
        return DocumentReader.get();
    }

}
```

---

## 2. 文本清洗

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Cleaner/PdfDocumentCleaner.java`

```java
@Service
public class PdfDocumentCleaner implements Cleaner{
    @Override
    public List<Document> cleaner(List<Document> documents) {
        List<Document> documentList = new ArrayList<>();
        for(Document document:documents){
            String text = document.getText();
            if(text.isEmpty()){
                continue;
            }
            String context = DocumentClear(text);
            if(context.isEmpty()){
                continue;
            }
            Document document1 = new Document(context,document.getMetadata());
            documentList.add(document1);

        }
        Debug(documents,documentList);
        return documentList;
    }

    private String DocumentClear(String text){
        return text
                // 去除不可见控制字符
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "")
                // 统一换行符
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                // 去除行首行尾空格
                .replaceAll("(?m)^[ \\t]+|[ \\t]+$", "")
                // 多个空行压缩为最多两个换行
                .replaceAll("\\n{3,}", "\n\n")
                // 多个空格压缩为一个
                .replaceAll("[ \\t]{2,}", " ")
                .trim();
    }

    public void Debug(List<Document> documents,List<Document>  documents1) {
        System.out.println("----------清洗前：-------");
        int i = 1;
        for(Document document:documents){
            System.out.printf("第%d页内容：%n",i);
            System.out.println(document.getText());
            System.out.println(document.getMetadata().toString());
            i++;
        }
        System.out.println("----------清洗前：-------");
        i=1;
        System.out.println("-----------清洗后：------");
        for(Document document:documents1){
            System.out.printf("第%d页内容：%n",i);
            System.out.println(document.getText());
            System.out.println(document.getMetadata().toString());
            i++;
        }
        System.out.println("-----------------------");
    }
}
```

---

## 3. 文档切分

### 3.1 手写切分器

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Splitter/CustomSplitter.java`

```java
@Service
public class CustomSplitter implements Splitter{

    @Override
    public List<Document> DocumentSplitter(List<Document> documents,int ChunkSize,int Overlap) {
        if(documents.isEmpty()){
            return List.of();
        }
        List<Document> documentList = Splitter(documents,ChunkSize,Overlap);

        return documentList;
    }
    public List<Document> Splitter(List<Document> documents,int chunkSize,int overlap)  {
        List<Document> documentList = new ArrayList<>();
        for(Document document:documents){
            String text = document.getText();
            int start = 0;
            while(start<=text.length()){
                int end = Math.min(start + chunkSize,text.length());
                start = start-overlap>0?start-overlap:0;
                String chunk = text.substring(start,end);
                Document document1 = new Document(chunk,document.getMetadata());
                documentList.add(document1);
                start += chunkSize;
            }

        }
        Debug(documents,documentList);
        return documentList;
    }
    public void Debug(List<Document> documents,List<Document>  documents1) {
        System.out.println("----------切分前：-------");
        int i = 1;
        for(Document document:documents){
            System.out.printf("第%d页内容：%n",i);
            System.out.printf(document.getText());
            System.out.printf(document.getMetadata().toString());
            i++;
        }
        System.out.println("-----------------------");

        System.out.println("---------切分后：--------");
        i = 1;
        for(Document document:documents1){
            System.out.printf("第%d块内容：%n",i);
            System.out.println(document.getText());
            System.out.println(document.getMetadata().toString());
            i++;
        }
        System.out.println("-----------------------");
    }
}
```

### 3.2 Token 切分器

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Splitter/MyTokenTextSplitter.java`

```java
@Service
public class MyTokenTextSplitter {

    public List<Document> DocumentSplitter(List<Document> documents){
        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(300)//每个分块的大小，单位是tokens
                .withMaxNumChunks(5)//最大分块数量，即最多允许切分为几块
                .withKeepSeparator(true)
                .withMinChunkSizeChars(200)
                .withMinChunkLengthToEmbed(10)
                .build();
        List<Document> documents1 = tokenTextSplitter.apply(documents);
        return documents1;
    }
    private List<Document> ChunkSerialNumber(List<Document> documents){
        for(int i = 0;i<documents.size();i++){
            Document document = documents.get(i);
            String documentId = document.getMetadata().get("documentId").toString();

        }
        return List.of();
    }

}
```

---

## 4. Embedding

### 4.1 直接把文档交给向量库

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Embedding/EmbeddingDocument.java`

```java
@Service
public class EmbeddingDocument implements Embedding {

    @Autowired
    private VectorStore vectorStore;
    @Autowired
    private CustomEmbedding customEmbedding;

    @Override
    public void add(List<Document> documents) {
        vectorStore.add(documents);
    }

    public void release(List<Document> documents) {
//        List<Document> documents1 = customEmbedding.embedding(documents);
        vectorStore.add(documents);
    }
}
```

### 4.2 手动向量化逻辑

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Embedding/CustomEmbedding.java`

```java
@Service
public class CustomEmbedding {
    @Autowired
    private EmbeddingModel openaiEmbeddingModel;

    public List<Document> embedding(List<Document> documents){
        if(documents.isEmpty()){
            return List.of();
        }
        List<String> textList = new ArrayList<>();
        for(Document document:documents){
            textList.add(openaiEmbeddingModel.getEmbeddingContent(document));
        }
        List<float[]> embeddings = openaiEmbeddingModel.embed(textList);
        for(int i = 0;i<embeddings.size();i++){
            float[] embedding = embeddings.get(i);
            documents.get(i).getMetadata().put("embedding",embedding);
        }
        return documents;
    }
}
```

---

## 5. PGVector

### 5.1 向量库操作封装

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Store/pgVectorStore.java`

```java
@Service
public class pgVectorStore {
    @Resource
    private VectorStore pgvector;

    public void add(List<Document> documents){
        pgvector.add(documents);
    }

}
```

### 5.2 PGVector 配置

来源文件：

- `src/main/resources/application.yml`

```yaml
spring:
  ai:
    openai:
      embedding:
        api-key: ${SILICONFLOW_API_KEY:}
        base-url: https://api.siliconflow.cn
        options:
          model: BAAI/bge-m3
    vectorstore:
      pgvector:
        initialize-schema: true
        index-type: hnsw
        distance-type: cosine_distance
        dimensions: 1024
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: postgres
```

---

## 6. TopK

### 6.1 请求对象里的 TopK 参数

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/entity/Requeste/RagChatRequest.java`

```java
@Data
public class RagChatRequest {
    @Min(value = 1)
    @Max(value = 500)
    @NotNull(message = "问题不能为空")
    String question;

    @NotNull(message = "知识库未选择")
    String kdId;

    String conversationId;

    @Min(value = 3)
    @Max(value = 8)
    @NotNull(message = "相似片段数量不在要求范围内")
    Integer topK;

    @Min(value = 0)
    @Max(value = 1)
    @NotNull(message = "查询知识片段的相似度阈值不在要求范围内")
    Double similarityThreshold;

    @NotNull
    @NotNull(message = "流式选项不能为空")
    Boolean stream;
}
```

### 6.2 检索时实际写死的 TopK

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

```java
SearchRequest searchRequest = SearchRequest.builder()
        .query(ragChatRequest.getQuestion())
        .topK(5)
        .similarityThreshold(0.75)
        .filterExpression("type == 'pdf'")
        .build();
```

---

## 7. 相似度阈值

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`
- `src/main/java/com/example/ragknowledgeassistant/entity/Requeste/RagChatRequest.java`

```java
@Min(value = 0)
@Max(value = 1)
@NotNull(message = "查询知识片段的相似度阈值不在要求范围内")
Double similarityThreshold;
```

```java
SearchRequest searchRequest = SearchRequest.builder()
        .query(ragChatRequest.getQuestion())
        .topK(5)
        .similarityThreshold(0.75)
        .filterExpression("type == 'pdf'")
        .build();
```

---

## 8. Prompt 拼接

### 8.1 RAG 检索上下文组织

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

```java
List<Source> sourceList = new ArrayList<>();
String context  = "";
for (int i = 0; i <documents.size() ; i++) {
    Document document = documents.get(i);
    //组织上下文
    String documentText = document.getText();
    String fileName= document.getMetadata().get("fila_name").toString();//哪个文件的
    String documentId = document.getMetadata().get("document_id").toString();
    String pageNumber = document.getMetadata().get("page_number").toString();//哪一页的
    Integer index = (Integer) document.getMetadata().get("index");//哪个切片
    context += "["+i+"]\n";
    context += document+"\n";
    context = context.formatted("来源文件：%s，文件ID：%D，页码：%s，切块索引：%s").formatted(fileName,documentId,pageNumber,index);
    //组装索引图
    Source source = new Source();
    source.setContext(documentText);
    source.setFileName(fileName);
    source.setPageNumber(pageNumber);
    source.setSerialNumber(i);
    sourceList.add(source);
}
```

### 8.2 RAG 问答 Prompt

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

```java
String answer = chatClient.prompt()
        .system("""
            你是一个专业的企业知识库问答助手。

            请严格遵守以下规则：
            1. 只能根据给定的上下文回答问题。
            2. 如果上下文中没有答案，请回答：“根据已知资料无法回答”。
            3. 不要编造不存在的信息。
            4. 回答要简洁、准确。
            5. 如果答案引用了上下文内容，请标注引用编号，例如：[1]、[2]。
            """)
        .user("""
                {context}
                ---
                {user}
                """.formatted(context,ragChatRequest.getQuestion()))
        .call()
        .content();
```

### 8.3 普通会话聊天 Prompt 拼接

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/gateway/OpenAiChatGateway.java`

```java
private StringBuilder buildUserPrompt(List<ChatMessage> historyMessages, String userMessage) {
    StringBuilder prompt = new StringBuilder();
    if (!historyMessages.isEmpty()) {
        prompt.append("以下是历史对话：\n");
        for (ChatMessage historyMessage : historyMessages) {
            String role = historyMessage.role() == ChatMessageRole.USER ? "用户" : "助手";
            prompt.append(role)
                    .append("：")
                    .append(historyMessage.content())
                    .append("\n");
        }
        prompt.append("---\n");
    }
    prompt.append("用户当前问题：").append(userMessage);
    return prompt;
}
```

---

## 9. SSE 流式回答

### 9.1 最简单的流式回答示例

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Controller/StreamAiController.java`

```java
@RestController
@RequestMapping("/ai")
public class StreamAiController {
    private final ChatClient chatClient;

    public StreamAiController(ChatClient.Builder builder){
        ChatClient client = builder
                .defaultSystem("你是一个AI助手，只能基于事实回答问题！")
                .build();
        this.chatClient = client;
    }

    @PostMapping("/stream")
    public Flux<String> chat(String message){
        Flux<String> content = chatClient.prompt()
                .user(message)
                .stream()
                .content();
        return content;
    }
}
```

### 9.2 SSE 接口声明

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/controller/ChatManagementController.java`

```java
@PostMapping(value = "/{sessionId}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> streamAsk(
        @PathVariable @Min(value = 1, message = "会话 id 必须大于 0") Long sessionId,
        @Valid @RequestBody AskChatRequest request
) {
    return chatManagementService.streamAsk(sessionId, request);
}
```

### 9.3 流式业务处理

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/service/ChatManagementService.java`

```java
public Flux<String> streamAsk(Long sessionId, AskChatRequest request) {
    ChatSession session = getRequiredSession(sessionId);
    String normalizedMessage = request.message().trim();

    List<ChatMessage> historyMessages = chatMessageRepository.findRecentBySessionId(
            sessionId,
            MAX_HISTORY_MESSAGES_FOR_MODEL
    );

    chatMessageRepository.save(new NewChatMessage(sessionId, ChatMessageRole.USER, normalizedMessage));

    StringBuilder fullAssistantAnswer = new StringBuilder();

    return chatGateway.streamAnswer(session.systemPrompt(), historyMessages, normalizedMessage)
            .doOnNext(fullAssistantAnswer::append)
            .doOnComplete(() -> {
                chatMessageRepository.save(
                        new NewChatMessage(sessionId, ChatMessageRole.ASSISTANT, fullAssistantAnswer.toString())
                );
                chatSessionRepository.updateTimestamp(sessionId);
            });
}
```

### 9.4 模型流式调用

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/chatmanagement/gateway/OpenAiChatGateway.java`

```java
@Override
public Flux<String> streamAnswer(String systemPrompt, List<ChatMessage> historyMessages, String userMessage) {
    StringBuilder userPrompt = buildUserPrompt(historyMessages, userMessage);
    return chatClient.prompt()
            .system(resolveSystemPrompt(systemPrompt))
            .user(userPrompt.toString())
            .stream()
            .content();
}
```

---

## 10. 引用来源

### 10.1 来源对象

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/entity/Source.java`

```java
@Data
public class Source {

    Integer serialNumber;
    String fileName;
    String pageNumber;
    Integer index;
    String context;

}
```

### 10.2 问答返回体

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/entity/Response/ChatResponse.java`

```java
@Valid
@Data
public class ChatResponse {

    String message;
    List<Source> sourceList;
}
```

### 10.3 从检索结果组装来源列表

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

```java
List<Source> sourceList = new ArrayList<>();
String context  = "";
for (int i = 0; i <documents.size() ; i++) {
    Document document = documents.get(i);
    //组织上下文
    String documentText = document.getText();
    String fileName= document.getMetadata().get("fila_name").toString();//哪个文件的
    String documentId = document.getMetadata().get("document_id").toString();
    String pageNumber = document.getMetadata().get("page_number").toString();//哪一页的
    Integer index = (Integer) document.getMetadata().get("index");//哪个切片
    context += "["+i+"]\n";
    context += document+"\n";
    context = context.formatted("来源文件：%s，文件ID：%D，页码：%s，切块索引：%s").formatted(fileName,documentId,pageNumber,index);
    //组装索引图
    Source source = new Source();
    source.setContext(documentText);
    source.setFileName(fileName);
    source.setPageNumber(pageNumber);
    source.setSerialNumber(i);
    sourceList.add(source);
}
```

### 10.4 从模型回答里提取引用编号

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

```java
Pattern pattern = Pattern.compile("\\d+");
Matcher matcher = pattern.matcher(answer);
List<String > group = new ArrayList<>();
while (matcher.find()){
    group.add(matcher.group());
}
List<Source> sources = new ArrayList<>();
for (int i = 0; i < group.size(); i++) {
    Source source = sourceList.get(i);
    Integer index = source.getIndex();
    if(group.contains(index)){
        sources.add(source);
    }
}
```

### 10.5 拼装最终返回体

来源文件：

- `src/main/java/com/example/ragknowledgeassistant/Service/ChatService.java`

```java
ChatResponse chatResponse = new ChatResponse();
chatResponse.setMessage(answer);
chatResponse.setSourceList(sources);
return chatResponse;
```

---

## 11. 这一份代码摘录最推荐的阅读顺序

如果你准备开始顺着代码走一遍，建议按这个顺序读：

1. 文档解析
2. 文本清洗
3. 文档切分
4. Embedding
5. PGVector
6. TopK / 相似度阈值
7. Prompt 拼接
8. SSE 流式回答
9. 引用来源

这样读下来，你会更容易看出这条链路的真实意图：

- 入库链路：解析 -> 清洗 -> 切分 -> 向量化 -> 入库
- 查询链路：提问 -> 检索 -> 过滤 -> 组装上下文 -> Prompt -> 回答 -> 引用来源
