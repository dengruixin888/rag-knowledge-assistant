package com.example.ragknowledgeassistant.rag.indexing;

import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Repository
public class JdbcChunkTextRepository implements ChunkTextRepository {

    private static final int MAX_KEYWORD_COUNT = 6;

    private final JdbcTemplate jdbcTemplate;

    public JdbcChunkTextRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void deleteByDocumentId(Long documentId) {
        jdbcTemplate.update("DELETE FROM rag_chunk WHERE document_id = ?", documentId);
    }

    @Override
    public void saveAll(Long knowledgeBaseId, Long documentId, List<Document> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return;
        }

        List<Object[]> batchArgs = chunks.stream()
                .map(chunk -> new Object[]{
                        knowledgeBaseId,
                        documentId,
                        metadataValue(chunk, "file_name", "unknown"),
                        metadataValue(chunk, "file_type", "unknown"),
                        metadataValue(chunk, "page_number", "unknown"),
                        parseChunkIndex(chunk.getMetadata().get("chunk_index")),
                        chunk.getText()
                })
                .toList();

        jdbcTemplate.batchUpdate(
                """
                        INSERT INTO rag_chunk (
                            knowledge_base_id,
                            document_id,
                            file_name,
                            file_type,
                            page_number,
                            chunk_index,
                            content
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (document_id, page_number, chunk_index)
                        DO UPDATE SET
                            file_name = EXCLUDED.file_name,
                            file_type = EXCLUDED.file_type,
                            content = EXCLUDED.content
                        """,
                batchArgs
        );
    }

    @Override
    public List<Document> search(Long knowledgeBaseId, String fileType, String query, int limit) {
        List<String> keywords = extractKeywords(query);
        if (keywords.isEmpty()) {
            return List.of();
        }

        StringBuilder sql = new StringBuilder(
                """
                        SELECT document_id,
                               file_name,
                               file_type,
                               page_number,
                               chunk_index,
                               content,
                               (
                        """
        );

        List<Object> params = new ArrayList<>();
        for (int i = 0; i < keywords.size(); i++) {
            if (i > 0) {
                sql.append(" + ");
            }
            sql.append("CASE WHEN LOWER(content) LIKE ? THEN 1 ELSE 0 END");
            params.add("%" + keywords.get(i) + "%");
        }

        sql.append(
                """
                               ) AS keyword_score
                        FROM rag_chunk
                        WHERE knowledge_base_id = ?
                          AND file_type = ?
                          AND (
                        """
        );
        params.add(knowledgeBaseId);
        params.add(fileType);

        for (int i = 0; i < keywords.size(); i++) {
            if (i > 0) {
                sql.append(" OR ");
            }
            sql.append("LOWER(content) LIKE ?");
            params.add("%" + keywords.get(i) + "%");
        }

        sql.append(
                """
                          )
                        ORDER BY keyword_score DESC, id ASC
                        LIMIT ?
                        """
        );
        params.add(limit);

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("kb_id", knowledgeBaseId.toString());
            metadata.put("file_id", String.valueOf(rs.getLong("document_id")));
            metadata.put("file_name", rs.getString("file_name"));
            metadata.put("file_type", rs.getString("file_type"));
            metadata.put("page_number", rs.getString("page_number"));
            metadata.put("chunk_index", rs.getInt("chunk_index"));
            metadata.put("keyword_score", rs.getInt("keyword_score"));
            metadata.put("retrieval_channel", "keyword");
            return new Document(rs.getString("content"), metadata);
        }, params.toArray());
    }

    private List<String> extractKeywords(String query) {
        if (!StringUtils.hasText(query)) {
            return List.of();
        }

        Set<String> keywords = new LinkedHashSet<>();
        for (String token : query.toLowerCase(Locale.ROOT).split("[\\s,.;:!?()\\[\\]{}，。；：！？（）【】《》、]+")) {
            if (token.length() >= 2) {
                keywords.add(token);
            }
            if (keywords.size() >= MAX_KEYWORD_COUNT) {
                break;
            }
        }
        return new ArrayList<>(keywords);
    }

    private String metadataValue(Document document, String key, String fallback) {
        Object value = document.getMetadata().get(key);
        return value == null ? fallback : value.toString();
    }

    private int parseChunkIndex(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString());
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }
}
