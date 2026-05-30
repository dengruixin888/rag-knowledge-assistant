package com.example.ragknowledgeassistant.knowledgebase.repository;

import com.example.ragknowledgeassistant.knowledgebase.model.KnowledgeBase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * 这一层是 Repository 的 JDBC 实现类。
 *
 * Repository 的职责很单一：
 * 只和数据库打交道。
 *
 * 它不负责判断“名称该不该重复”这种业务规则，
 * 它只负责执行 SQL，把数据存进去或取出来。
 */
@Repository
public class JdbcKnowledgeBaseRepository implements KnowledgeBaseRepository {

    /**
     * 这段 SQL 是多个查询会共用的基础部分。
     * 先把公共部分提出来，后面就不用重复写。
     */
    private static final String BASE_SELECT = """
            SELECT id, name, description, created_at, updated_at
            FROM knowledge_base
            """;

    /**
     * JdbcTemplate 是 Spring 提供的数据库工具类，
     * 可以帮我们简化 JDBC 代码。
     */
    private final JdbcTemplate jdbcTemplate;

    /**
     * RowMapper 的作用是：
     * 把数据库查出来的一行数据，转换成一个 Java 对象。
     */
    private final RowMapper<KnowledgeBase> knowledgeBaseRowMapper = this::mapRow;

    public JdbcKnowledgeBaseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 往数据库里新增一条知识库记录。
     *
     * RETURNING id 是 PostgreSQL 的能力：
     * 插入成功后，顺便把新生成的主键 id 返回给我们。
     *
     * 拿到 id 之后再查一次，是为了拿到数据库最终保存的完整数据，
     * 比如 created_at、updated_at 这些字段。
     */
    @Override
    public KnowledgeBase save(String name, String description) {
        Long id = jdbcTemplate.queryForObject(
                """
                        INSERT INTO knowledge_base (name, description, created_at, updated_at)
                        VALUES (?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                        RETURNING id
                        """,
                Long.class,
                name,
                description
        );
        if (id == null) {
            throw new IllegalStateException("创建知识库失败");
        }
        return findById(id).orElseThrow(() -> new IllegalStateException("创建知识库后无法查询到结果"));
    }

    /**
     * 按 id 查询单条数据。
     *
     * 这里返回 Optional，是因为数据库里可能根本查不到。
     * Optional 能提醒调用方：这个结果“不一定有值”。
     */
    @Override
    public Optional<KnowledgeBase> findById(Long id) {
        List<KnowledgeBase> knowledgeBases = jdbcTemplate.query(
                BASE_SELECT + " WHERE id = ?",
                knowledgeBaseRowMapper,
                id
        );
        return knowledgeBases.stream().findFirst();
    }

    /**
     * 查询知识库列表。
     *
     * 分两种情况：
     * 1. keyword 没传：查全部
     * 2. keyword 传了：做模糊查询
     *
     * LOWER(...) 的作用是忽略大小写。
     */
    @Override
    public List<KnowledgeBase> findAll(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return jdbcTemplate.query(
                    BASE_SELECT + " ORDER BY created_at DESC, id DESC",
                    knowledgeBaseRowMapper
            );
        }

        String fuzzyKeyword = "%" + keyword.trim() + "%";
        return jdbcTemplate.query(
                BASE_SELECT + """
                         WHERE LOWER(name) LIKE LOWER(?)
                            OR LOWER(COALESCE(description, '')) LIKE LOWER(?)
                         ORDER BY created_at DESC, id DESC
                        """,
                knowledgeBaseRowMapper,
                fuzzyKeyword,
                fuzzyKeyword
        );
    }

    /**
     * 判断名称是否已经存在。
     *
     * COUNT(1) 返回的是符合条件的记录条数。
     * 只要大于 0，就说明已经有同名知识库了。
     */
    @Override
    public boolean existsByName(String name) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM knowledge_base WHERE LOWER(name) = LOWER(?)",
                Integer.class,
                name
        );
        return count != null && count > 0;
    }

    /**
     * 按 id 删除。
     *
     * jdbcTemplate.update(...) 返回“受影响的行数”：
     * - 1：说明真的删掉了一条
     * - 0：说明没有这个 id
     */
    @Override
    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM knowledge_base WHERE id = ?", id) > 0;
    }

    /**
     * 把数据库结果集 ResultSet 里的一行数据，
     * 转成一个 KnowledgeBase 对象。
     */
    private KnowledgeBase mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new KnowledgeBase(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}
