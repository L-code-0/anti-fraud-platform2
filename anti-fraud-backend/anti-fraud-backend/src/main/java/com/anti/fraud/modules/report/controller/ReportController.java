package com.anti.fraud.modules.report.controller;

import com.anti.fraud.common.exception.BusinessException;
import com.anti.fraud.common.result.Result;
import com.anti.fraud.common.utils.RedisUtils;
import com.anti.fraud.common.utils.SecurityUtils;
import com.anti.fraud.modules.file.service.FileService;
import com.anti.fraud.modules.report.entity.Report;
import com.anti.fraud.modules.report.service.ReportService;
import com.anti.fraud.modules.user.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 举报控制器 - 安全修复版
 * 修复了横向越权和幂等性问题
 */
@RestController
@RequestMapping("/api/report")
@Tag(name = "举报管理", description = "举报相关接口")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final FileService fileService;
    private final RedisUtils redisUtils;

    /**
     * 提交举报 - 修复：增加幂等性校验
     */
    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "提交举报")
    public Result<?> submitReport(@RequestBody Report report) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 幂等性校验：基于内容哈希
        String idempotentKey = "report:idempotent:" + userId + ":" + (report.getContent() != null ? report.getContent().hashCode() : 0);
        if (redisUtils.hasKey(idempotentKey)) {
            return Result.fail("请勿重复提交");
        }
        
        // 设置幂等键（10分钟内有效）
        redisUtils.set(idempotentKey, "1", 10, TimeUnit.MINUTES);
        
        // 强制设置举报人ID为当前用户，防止横向越权
        report.setReporterId(userId);
        report.setReporterName(SecurityUtils.getCurrentUsername());
        
        reportService.submitReport(report);
        return Result.success("举报提交成功");
    }

    @PostMapping("/upload-evidence")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "上传举报证据文件")
    public Result<?> uploadEvidenceFile(
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "文件类型: image, document, audio") @RequestParam String fileType) {
        return Result.success(fileService.uploadFile(file, "report_evidence", "report", null));
    }

    @PostMapping("/upload-evidence/batch")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "批量上传举报证据文件")
    public Result<?> batchUploadEvidenceFiles(
            @RequestParam("files") MultipartFile[] files,
            @Parameter(description = "文件类型: image, document, audio") @RequestParam String fileType) {
        return Result.success(fileService.batchUploadFiles(files, "report_evidence", "report", null));
    }

    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "获取举报列表")
    public Result<?> getReportList() {
        // 管理员可以看所有举报，普通用户只看自己的
        return Result.success(reportService.getReportList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "获取举报详情")
    public Result<?> getReportDetail(@Parameter(description = "举报ID") @PathVariable Long id) {
        // 校验举报归属
        reportService.checkReportAccess(id);
        return Result.success(reportService.getReportDetail(id));
    }

    @GetMapping("/{id}/files")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "获取举报证据文件")
    public Result<?> getReportFiles(@Parameter(description = "举报ID") @PathVariable Long id) {
        // 校验举报归属
        reportService.checkReportAccess(id);
        return Result.success(reportService.getReportFiles(id));
    }

    @PostMapping("/{id}/add-files")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    @Operation(summary = "为举报添加证据文件")
    public Result<?> addReportFiles(
            @Parameter(description = "举报ID") @PathVariable Long id,
            @RequestBody List<Long> fileIds) {
        // 校验举报归属，只能添加自己举报的证据
        reportService.checkReportOwnership(id);
        reportService.addReportFiles(id, fileIds);
        return Result.success("添加证据文件成功");
    }

    @DeleteMapping("/{id}/files/{fileId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    @Operation(summary = "移除举报证据文件")
    public Result<?> removeReportFile(
            @Parameter(description = "举报ID") @PathVariable Long id,
            @Parameter(description = "文件ID") @PathVariable Long fileId) {
        // 校验举报归属
        reportService.checkReportOwnership(id);
        reportService.removeReportFile(id, fileId);
        return Result.success("移除证据文件成功");
    }
}
