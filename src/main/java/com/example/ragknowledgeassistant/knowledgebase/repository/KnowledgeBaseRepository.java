package com.example.ragknowledgeassistant.knowledgebase.repository;

import com.example.ragknowledgeassistant.knowledgebase.model.KnowledgeBase;

import java.util.List;
import java.util.Optional;

/**
 * 这是 Repository 接口。
 *
 * 接口的作用可以简单理解成“先约定能力”：
 * 业务层只需要知道这里有哪些数据库操作可用，
 * 不需要关心底层到底是用 JDBC 还是别的技术实现。
 */
public interface KnowledgeBaseRepository {

    /**
     * 保存一条知识库记录。
     */
    KnowledgeBase save(String name, String description);

    /**
     * 按 id 查询一条知识库记录。
     */
    Optional<KnowledgeBase> findById(Long id);

    /**
     * 查询知识库列表，可带关键字搜索。
     */
    List<KnowledgeBase> findAll(String keyword);

    /**
     * 判断名称是否已经存在。
     */
    boolean existsByName(String name);

    /**
     * 按 id 删除。
     * 返回值表示是否真的删到了数据。
     */
    boolean deleteById(Long id);
}
