package com.example.ragknowledgeassistant.rag.Store;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;

import java.util.List;

public interface RagVectorStore {

    /** 批量写入,内部会分批和重试 */
    void add(List<Document> documents);

    /** 按 ID 删除 */
    void deleteByIds(List<String> ids);

    /** 按 metadata 过滤删除,如 "docId == 'abc'" */
    void deleteByFilter(String filterExpression);

    /** 基础语义检索 */
    List<Document> search(String query, int topK);

    /** 进阶检索:带阈值 + metadata 过滤 */
    List<Document> search(String query, int topK,
                          double threshold, String filterExpression);
}
