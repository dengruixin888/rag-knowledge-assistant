package com.example.ragknowledgeassistant.chatmanagement.repository;

import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessage;
import com.example.ragknowledgeassistant.chatmanagement.model.ChatMessageRole;
import com.example.ragknowledgeassistant.chatmanagement.model.NewChatMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 消息 Repository 的 JDBC 实现。
 */
@Repository
public class JdbcChatMessageRepository implements ChatMessageRepository {

    private static final String BASE_SELECT = """
            SELECT id, session_id, role, content, created_at
            FROM chat_message
            """;

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ChatMessage> chatMessageRowMapper = this::mapRow;

    public JdbcChatMessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ChatMessage save(NewChatMessage newChatMessage) {
        Long id = jdbcTemplate.queryForObject(
                """
                        INSERT INTO chat_message (session_id, role, content, created_at)
                        VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                        RETURNING id
                        """,
                Long.class,
                newChatMessage.sessionId(),
                newChatMessage.role().name(),
                newChatMessage.content()
        );

        if (id == null) {
            throw new IllegalStateException("保存聊天消息失败");
        }

        return jdbcTemplate.query(
                        BASE_SELECT + " WHERE id = ?",
                        chatMessageRowMapper,
                        id
                )
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("保存聊天消息后无法查询到结果"));
    }

    @Override
    public List<ChatMessage> findBySessionId(Long sessionId) {
        return jdbcTemplate.query(
                BASE_SELECT + " WHERE session_id = ? ORDER BY id ASC",
                chatMessageRowMapper,
                sessionId
        );
    }

    @Override
    public List<ChatMessage> findRecentBySessionId(Long sessionId, int limit) {
        return jdbcTemplate.query(
                """
                        SELECT id, session_id, role, content, created_at
                        FROM (
                            SELECT id, session_id, role, content, created_at
                            FROM chat_message
                            WHERE session_id = ?
                            ORDER BY id DESC
                            LIMIT ?
                        ) recent_messages
                        ORDER BY id ASC
                        """,
                chatMessageRowMapper,
                sessionId,
                limit
        );
    }

    private ChatMessage mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ChatMessage(
                rs.getLong("id"),
                rs.getLong("session_id"),
                ChatMessageRole.valueOf(rs.getString("role")),
                rs.getString("content"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
