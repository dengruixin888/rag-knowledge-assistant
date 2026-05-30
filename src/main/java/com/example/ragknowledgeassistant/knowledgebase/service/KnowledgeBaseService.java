package com.example.ragknowledgeassistant.knowledgebase.service;

import com.example.ragknowledgeassistant.documentmanagement.repository.KnowledgeDocumentRepository;
import com.example.ragknowledgeassistant.knowledgebase.dto.CreateKnowledgeBaseRequest;
import com.example.ragknowledgeassistant.knowledgebase.dto.KnowledgeBaseResponse;
import com.example.ragknowledgeassistant.knowledgebase.exception.DuplicateKnowledgeBaseException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseHasDocumentsException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import com.example.ragknowledgeassistant.knowledgebase.model.KnowledgeBase;
import com.example.ragknowledgeassistant.knowledgebase.repository.KnowledgeBaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 这一层叫 Service，也就是业务层。
 *
 * 你可以这样理解三层分工：
 * - Controller：接请求、回结果
 * - Service：写业务规则
 * - Repository：操作数据库
 *
 * 这个类的重点不是“怎么连数据库”，
 * 而是“知识库管理应该遵守什么规则”。
 */
@Service
public class KnowledgeBaseService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    /**
     * 这个 Repository 用来检查“知识库下面是否还有文档”。
     * 这样删除知识库时就能做保护，避免留下脏数据。
     */
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;

    public KnowledgeBaseService(
            KnowledgeBaseRepository knowledgeBaseRepository,
            KnowledgeDocumentRepository knowledgeDocumentRepository
    ) {
        this.knowledgeBaseRepository = knowledgeBaseRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
    }

    /**
     * 创建知识库的完整业务流程：
     * 1. 去掉名称前后的空格
     * 2. 检查名称是否重复
     * 3. 处理 description，把空白内容变成 null
     * 4. 调用 Repository 写入数据库
     * 5. 把数据库对象转成接口返回对象
     */
    public KnowledgeBaseResponse create(CreateKnowledgeBaseRequest request) {
        String normalizedName = request.name().trim();
        if (knowledgeBaseRepository.existsByName(normalizedName)) {
            throw new DuplicateKnowledgeBaseException(normalizedName);
        }

        String normalizedDescription = normalizeDescription(request.description());
        KnowledgeBase knowledgeBase = knowledgeBaseRepository.save(normalizedName, normalizedDescription);
        return toResponse(knowledgeBase);
    }

    /**
     * 根据 id 查询知识库。
     * 如果找不到，会抛出自定义异常。
     */
    public KnowledgeBaseResponse getById(Long id) {
        return toResponse(getRequiredKnowledgeBase(id));
    }

    /**
     * 查询知识库列表。
     * keyword 可以为空，也可以带关键字做搜索。
     */
    public List<KnowledgeBaseResponse> list(String keyword) {
        return knowledgeBaseRepository.findAll(keyword)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * 删除知识库。
     *
     * 这里增加了一层保护：
     * 如果知识库下面还有文档，就不允许直接删除。
     * 必须先删文档，再删知识库。
     */
    public void deleteById(Long id) {
        getRequiredKnowledgeBase(id);

        if (knowledgeDocumentRepository.countByKnowledgeBaseId(id) > 0) {
            throw new KnowledgeBaseHasDocumentsException(id);
        }

        if (!knowledgeBaseRepository.deleteById(id)) {
            throw new KnowledgeBaseNotFoundException(id);
        }
    }

    /**
     * 这是一个“小工具方法”：
     * 按 id 查数据，查不到就直接报错。
     */
    private KnowledgeBase getRequiredKnowledgeBase(Long id) {
        return knowledgeBaseRepository.findById(id)
                .orElseThrow(() -> new KnowledgeBaseNotFoundException(id));
    }

    /**
     * description 如果只是空格，那在业务上等于“没有描述”。
     * 所以这里统一把它转成 null。
     */
    private String normalizeDescription(String description) {
        if (!StringUtils.hasText(description)) {
            return null;
        }
        return description.trim();
    }

    /**
     * 把数据库层的对象，转换成接口层要返回的对象。
     */
    private KnowledgeBaseResponse toResponse(KnowledgeBase knowledgeBase) {
        return new KnowledgeBaseResponse(
                knowledgeBase.id(),
                knowledgeBase.name(),
                knowledgeBase.description(),
                knowledgeBase.createdAt(),
                knowledgeBase.updatedAt()
        );
    }
}
