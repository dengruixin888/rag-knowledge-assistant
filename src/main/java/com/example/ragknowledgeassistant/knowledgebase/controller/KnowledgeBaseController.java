package com.example.ragknowledgeassistant.knowledgebase.controller;

import com.example.ragknowledgeassistant.knowledgebase.dto.CreateKnowledgeBaseRequest;
import com.example.ragknowledgeassistant.knowledgebase.dto.KnowledgeBaseResponse;
import com.example.ragknowledgeassistant.knowledgebase.service.KnowledgeBaseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * 这一层叫 Controller。
 * 你可以把它理解成“后端接口的门口”。
 *
 * 当前端、Postman 或者别的系统发 HTTP 请求时，
 * 请求会先到这里，再由这里转交给 Service 层处理。
 *
 * 它自己的职责尽量简单：
 * 1. 接收请求参数
 * 2. 调用业务层
 * 3. 把结果返回给调用方
 */
@Validated
@RestController
@RequestMapping("/knowledge-bases")
public class KnowledgeBaseController {

    /**
     * Service 层负责真正的业务逻辑。
     * Controller 不自己写业务，避免代码越写越乱。
     */
    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeBaseController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    /**
     * 创建知识库。
     *
     * @RequestBody 表示：从请求体里的 JSON 拿数据。
     * @Valid 表示：先按 DTO 上的校验规则检查参数，再进入方法。
     *
     * 这里返回 201 Created，表示“资源创建成功”。
     * 同时会在响应头里带上新资源的地址。
     */
    @PostMapping
    public ResponseEntity<KnowledgeBaseResponse> create(@Valid @RequestBody CreateKnowledgeBaseRequest request) {
        KnowledgeBaseResponse response = knowledgeBaseService.create(request);
        return ResponseEntity
                .created(URI.create("/knowledge-bases/" + response.id()))
                .body(response);
    }

    /**
     * 按 id 查询单个知识库。
     *
     * 例如请求：
     * GET /knowledge-bases/1
     *
     * 这里的 1 就会被映射成 id。
     */
    @GetMapping("/{id}")
    public KnowledgeBaseResponse getById(@PathVariable @Min(value = 1, message = "知识库 id 必须大于 0") Long id) {
        return knowledgeBaseService.getById(id);
    }

    /**
     * 按 id 删除知识库。
     *
     * 删除成功返回 204 No Content，
     * 表示“操作成功，但没有额外内容返回”。
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable @Min(value = 1, message = "知识库 id 必须大于 0") Long id) {
        knowledgeBaseService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 查询知识库列表。
     *
     * keyword 是可选参数：
     * - 不传 keyword：查全部
     * - 传了 keyword：按名称或描述做模糊搜索
     */
    @GetMapping
    public List<KnowledgeBaseResponse> list(@RequestParam(required = false) String keyword) {
        return knowledgeBaseService.list(keyword);
    }
}
