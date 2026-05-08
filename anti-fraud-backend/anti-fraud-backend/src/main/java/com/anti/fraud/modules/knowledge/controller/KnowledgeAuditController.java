package com.anti.fraud.modules.knowledge.controller;

import com.anti.fraud.common.result.Result;
import com.anti.fraud.modules.knowledge.dto.KnowledgeAuditDTO;
import com.anti.fraud.modules.knowledge.service.KnowledgeAuditService;
import com.anti.fraud.modules.knowledge.vo.KnowledgeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 知识审核控制器
 */
@Tag(name = "知识审核管理", description = "知识内容审核、审核历史查询")
@RestController
@RequestMapping("/api/knowledge/audit")
@RequiredArgsConstructor
public class KnowledgeAuditController {

    private final KnowledgeAuditService auditService;

    @Operation(summary = "审核知识内容", description = "管理员审核知识内容，通过或驳回")
    @PostMapping("/audit")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AUDITOR')")
    public Result<String> auditKnowledge(
            @Valid @RequestBody KnowledgeAuditDTO dto,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @Parameter(hidden = true) @RequestAttribute("userName") String userName) {
        auditService.auditKnowledge(dto, userId, userName);
        return Result.success("审核完成");
    }

    @Operation(summary = "获取审核历史", description = "获取某个知识内容的审核历史")
    @GetMapping("/history/{knowledgeId}")
    public Result<List<KnowledgeVO>> getAuditHistory(
            @Parameter(description = "知识ID") @PathVariable Long knowledgeId) {
        List<KnowledgeVO> history = auditService.getAuditHistory(knowledgeId);
        return Result.success(history);
    }

    @Operation(summary = "获取待审核列表", description = "获取所有待审核的知识内容")
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AUDITOR')")
    public Result<List<KnowledgeVO>> getPendingList() {
        List<KnowledgeVO> pendingList = auditService.getPendingList();
        return Result.success(pendingList);
    }

    @Operation(summary = "批量审核", description = "批量审核知识内容")
    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> batchAudit(
            @Valid @RequestBody List<KnowledgeAuditDTO> dtos,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @Parameter(hidden = true) @RequestAttribute("userName") String userName) {
        auditService.batchAudit(dtos, userId, userName);
        return Result.success("批量审核完成");
    }
}
