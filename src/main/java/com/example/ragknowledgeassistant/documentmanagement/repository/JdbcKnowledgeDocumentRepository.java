package com.example.ragknowledgeassistant.documentmanagement.repository;

import com.example.ragknowledgeassistant.documentmanagement.model.DocumentStatus;
import com.example.ragknowledgeassistant.documentmanagement.model.KnowledgeDocument;
import com.example.ragknowledgeassistant.documentmanagement.model.NewKnowledgeDocument;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 这是文档 Repository 的 JDBC 实现类。
 *
 * 它的职责就是执行 SQL，不负责业务判断。
 */
@Repository
public class JdbcKnowledgeDocumentRepository implements KnowledgeDocumentRepository {

    private static final String BASE_SELECT = """
            SELECT id,
                   knowledge_base_id,
                   original_file_name,
                   stored_file_name,
                   content_type,
                   file_size,
                   storage_path,
                   status,
                   vectorization_request_count,
                   last_vectorization_requested_at,
                   last_error_message,
                   created_at,
                   updated_at
            FROM knowledge_document
            """;

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<KnowledgeDocument> knowledgeDocumentRowMapper = this::mapRow;

    public JdbcKnowledgeDocumentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 新增一条文档记录。
     */
    @Override
    public KnowledgeDocument save(NewKnowledgeDocument newKnowledgeDocument) {
        Long id = jdbcTemplate.queryForObject(
                """
                        INSERT INTO knowledge_document (
                            knowledge_base_id,
                            original_file_name,
                            stored_file_name,
                            content_type,
                            file_size,
                            storage_path,
                            status,
                            vectorization_request_count,
                            last_vectorization_requested_at,
                            last_error_message,
                            created_at,
                            updated_at
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                        RETURNING id
                        """,
                Long.class,
                newKnowledgeDocument.knowledgeBaseId(),
                newKnowledgeDocument.originalFileName(),
                newKnowledgeDocument.storedFileName(),
                newKnowledgeDocument.contentType(),
                newKnowledgeDocument.fileSize(),
                newKnowledgeDocument.storagePath(),
                newKnowledgeDocument.status().name(),
                newKnowledgeDocument.vectorizationRequestCount(),
                newKnowledgeDocument.lastVectorizationRequestedAt(),
                newKnowledgeDocument.lastErrorMessage()
        );

        if (id == null) {
            throw new IllegalStateException("创建文档记录失败");
        }

        return findById(id).orElseThrow(() -> new IllegalStateException("创建文档记录后无法查询到结果"));
    }

    /**
     * 根据文档 id 查询单条记录。
     */
    @Override
    public Optional<KnowledgeDocument> findById(Long documentId) {
        List<KnowledgeDocument> documents = jdbcTemplate.query(
                BASE_SELECT + " WHERE id = ?",
                knowledgeDocumentRowMapper,
                documentId
        );
        return documents.stream().findFirst();
    }

    /**
     * 查询某个知识库下的文档列表。
     *
     * 支持按关键字和状态筛选。
     */
    @Override
    public List<KnowledgeDocument> findByKnowledgeBaseId(Long knowledgeBaseId, String keyword, DocumentStatus status) {
        StringBuilder sql = new StringBuilder(BASE_SELECT)
                .append(" WHERE knowledge_base_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(knowledgeBaseId);

        if (StringUtils.hasText(keyword)) {
            sql.append(" AND LOWER(original_file_name) LIKE LOWER(?)");
            params.add("%" + keyword.trim() + "%");
        }

        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name());
        }

        sql.append(" ORDER BY created_at DESC, id DESC");

        return jdbcTemplate.query(sql.toString(), knowledgeDocumentRowMapper, params.toArray());
    }

    /**
     * 按 id 删除一条文档记录。
     */
    @Override
    public boolean deleteById(Long documentId) {
        return jdbcTemplate.update("DELETE FROM knowledge_document WHERE id = ?", documentId) > 0;
    }

    /**
     * 重新发起向量化时，更新文档状态和请求次数。
     */
    @Override
    public KnowledgeDocument updateVectorizationRequest(
            Long documentId,
            DocumentStatus status,
            Integer vectorizationRequestCount,
            LocalDateTime lastVectorizationRequestedAt,
            String lastErrorMessage
    ) {
        jdbcTemplate.update(
                """
                        UPDATE knowledge_document
                        SET status = ?,
                            vectorization_request_count = ?,
                            last_vectorization_requested_at = ?,
                            last_error_message = ?,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE id = ?
                        """,
                status.name(),
                vectorizationRequestCount,
                lastVectorizationRequestedAt,
                lastErrorMessage,
                documentId
        );

        return findById(documentId).orElseThrow(() -> new IllegalStateException("更新文档状态后无法查询到结果"));
    }

    /**
     * 统计某个知识库下有多少文档。
     *
     * 这个方法主要给“删除知识库前检查是否还有文档”使用。
     */
    @Override
    public long countByKnowledgeBaseId(Long knowledgeBaseId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM knowledge_document WHERE knowledge_base_id = ?",
                Long.class,
                knowledgeBaseId
        );
        return count == null ? 0L : count;
    }

    /**
     * 把数据库一行记录转换成 Java 对象。
     */
    private KnowledgeDocument mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new KnowledgeDocument(
                rs.getLong("id"),
                rs.getLong("knowledge_base_id"),
                rs.getString("original_file_name"),
                rs.getString("stored_file_name"),
                rs.getString("content_type"),
                rs.getLong("file_size"),
                rs.getString("storage_path"),
                DocumentStatus.valueOf(rs.getString("status")),
                rs.getInt("vectorization_request_count"),
                rs.getTimestamp("last_vectorization_requested_at") == null
                        ? null
                        : rs.getTimestamp("last_vectorization_requested_at").toLocalDateTime(),
                rs.getString("last_error_message"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}
