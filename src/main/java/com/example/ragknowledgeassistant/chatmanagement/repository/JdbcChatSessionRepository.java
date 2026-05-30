package com.example.ragknowledgeassistant.chatmanagement.repository;

import com.example.ragknowledgeassistant.chatmanagement.model.ChatSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * 会话 Repository 的 JDBC 实现。
 */
@Repository
public class JdbcChatSessionRepository implements ChatSessionRepository {

    private static final String BASE_SELECT = """
            SELECT id, title, system_prompt, created_at, updated_at
            FROM chat_session
            """;

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ChatSession> chatSessionRowMapper = this::mapRow;

    public JdbcChatSessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ChatSession save(String title, String systemPrompt) {
        Long id = jdbcTemplate.queryForObject(
                """
                        INSERT INTO chat_session (title, system_prompt, created_at, updated_at)
                        VALUES (?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                        RETURNING id
                        """,
                Long.class,
                title,
                systemPrompt
        );

        if (id == null) {
            throw new IllegalStateException("创建会话失败");
        }

        return findById(id).orElseThrow(() -> new IllegalStateException("创建会话后无法查询到结果"));
    }

    @Override
    public Optional<ChatSession> findById(Long sessionId) {
        List<ChatSession> sessions = jdbcTemplate.query(
                BASE_SELECT + " WHERE id = ?",
                chatSessionRowMapper,
                sessionId
        );
        return sessions.stream().findFirst();
    }

    @Override
    public ChatSession updateTimestamp(Long sessionId) {
        jdbcTemplate.update(
                "UPDATE chat_session SET updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                sessionId
        );
        return findById(sessionId).orElseThrow(() -> new IllegalStateException("更新会话时间后无法查询到结果"));
    }

    private ChatSession mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ChatSession(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("system_prompt"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}
