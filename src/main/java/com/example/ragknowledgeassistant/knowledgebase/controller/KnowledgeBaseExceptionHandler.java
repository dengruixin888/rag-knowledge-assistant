package com.example.ragknowledgeassistant.knowledgebase.controller;

import com.example.ragknowledgeassistant.knowledgebase.dto.ErrorResponse;
import com.example.ragknowledgeassistant.knowledgebase.exception.DuplicateKnowledgeBaseException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseHasDocumentsException;
import com.example.ragknowledgeassistant.knowledgebase.exception.KnowledgeBaseNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * 这个类专门负责统一处理异常。
 */
@RestControllerAdvice(assignableTypes = KnowledgeBaseController.class)
public class KnowledgeBaseExceptionHandler {

    @ExceptionHandler(KnowledgeBaseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(KnowledgeBaseNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "KNOWLEDGE_BASE_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(KnowledgeBaseHasDocumentsException.class)
    public ResponseEntity<ErrorResponse> handleKnowledgeBaseHasDocuments(KnowledgeBaseHasDocumentsException exception) {
        return buildResponse(HttpStatus.CONFLICT, "KNOWLEDGE_BASE_HAS_DOCUMENTS", exception.getMessage());
    }

    @ExceptionHandler({DuplicateKnowledgeBaseException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> handleDuplicate(RuntimeException exception) {
        return buildResponse(HttpStatus.CONFLICT, "KNOWLEDGE_BASE_DUPLICATE", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "请求参数不合法";
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", exception.getMessage());
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus httpStatus, String code, String message) {
        return ResponseEntity.status(httpStatus)
                .body(new ErrorResponse(code, message, LocalDateTime.now()));
    }
}
