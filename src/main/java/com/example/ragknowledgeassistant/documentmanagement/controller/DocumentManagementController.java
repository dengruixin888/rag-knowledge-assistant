package com.example.ragknowledgeassistant.documentmanagement.controller;

import com.example.ragknowledgeassistant.documentmanagement.dto.DocumentResponse;
import com.example.ragknowledgeassistant.documentmanagement.model.DocumentStatus;
import com.example.ragknowledgeassistant.documentmanagement.service.DocumentManagementService;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

/**
 * 这是文档管理接口层。
 *
 * 这层直接对外暴露“上传、列表、状态、删除、重新向量化”几个接口。
 */
@Validated
@RestController
@RequestMapping
public class DocumentManagementController {

    private final DocumentManagementService documentManagementService;

    public DocumentManagementController(DocumentManagementService documentManagementService) {
        this.documentManagementService = documentManagementService;
    }

    /**
     * 上传文档到指定知识库。
     */
    @PostMapping("/knowledge-bases/{knowledgeBaseId}/documents")
    public ResponseEntity<DocumentResponse> upload(
            @PathVariable @Min(value = 1, message = "知识库 id 必须大于 0") Long knowledgeBaseId,
            @RequestParam("file") MultipartFile file
    ) {
        DocumentResponse response = documentManagementService.upload(knowledgeBaseId, file);
        return ResponseEntity
                .created(URI.create("/documents/" + response.id() + "/status"))
                .body(response);
    }

    /**
     * 查询某个知识库下的文档列表。
     */
    @GetMapping("/knowledge-bases/{knowledgeBaseId}/documents")
    public List<DocumentResponse> list(
            @PathVariable @Min(value = 1, message = "知识库 id 必须大于 0") Long knowledgeBaseId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) DocumentStatus status
    ) {
        return documentManagementService.list(knowledgeBaseId, keyword, status);
    }

    /**
     * 查看单个文档状态。
     */
    @GetMapping("/documents/{documentId}/status")
    public DocumentResponse getStatus(
            @PathVariable @Min(value = 1, message = "文档 id 必须大于 0") Long documentId
    ) {
        return documentManagementService.getStatus(documentId);
    }

    /**
     * 删除文档。
     */
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> delete(
            @PathVariable @Min(value = 1, message = "文档 id 必须大于 0") Long documentId
    ) {
        documentManagementService.delete(documentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 重新向量化。
     *
     * 这次实现的是“重新排队/重置状态”，不是真正执行向量化。
     */
    @PostMapping("/documents/{documentId}/revectorize")
    public DocumentResponse revectorize(
            @PathVariable @Min(value = 1, message = "文档 id 必须大于 0") Long documentId
    ) {
        return documentManagementService.revectorize(documentId);
    }
}
