package com.example.ragknowledgeassistant.knowledgebase.dto;

import java.time.LocalDateTime;

/**
 * 这是统一的错误返回对象。
 *
 * code：
 * 用来表示错误类型，方便前端或调用方识别。
 *
 * message：
 * 给人看的错误说明。
 *
 * timestamp：
 * 记录错误发生时间，方便排查问题。
 */
public record ErrorResponse(
        String code,
        String message,
        LocalDateTime timestamp
) {
}
