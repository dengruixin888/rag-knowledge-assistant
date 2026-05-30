package com.example.ragknowledgeassistant.documentmanagement.controller;

import com.example.ragknowledgeassistant.documentmanagement.dto.ErrorResponse;
import com.example.ragknowledgeassistant.documentmanagement.exception.DocumentNotFoundException;
import com.example.ragknowledgeassistant.documentmanagement.exception.DocumentStorageException;
import com.example.ragknowledgeassistant.documentmanagement.exception.UnsupportedDocumentTypeException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * 统一处理文档管理接口抛出的异常。
 */
@RestControllerAdvice(assignableTypes = DocumentManagementController.class)
public class DocumentManagementExceptionHandler {

    @ExceptionHandler(KnowledgeBaseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleKnowledgeBaseNotFound(KnowledgeBaseNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "KNOWLEDGE_BASE_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(DocumentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDocumentNotFound(DocumentNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "DOCUMENT_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            UnsupportedDocumentTypeException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "BAD_REQUEST", exception.getMessage());
    }

    @ExceptionHandler(DocumentStorageException.class)
    public ResponseEntity<ErrorResponse> handleStorageException(DocumentStorageException exception) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "DOCUMENT_STORAGE_ERROR", exception.getMessage());
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(code, message, LocalDateTime.now()));
    }
}
