package com.anti.fraud.modules.file.controller;

import com.anti.fraud.common.annotation.AuditLog;
import com.anti.fraud.common.result.Result;
import com.anti.fraud.modules.file.entity.FileInfo;
import com.anti.fraud.modules.file.service.FileService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件管理控制器 - 安全增强版
 * 为所有接口添加了权限注解
 */
@Tag(name = "文件管理", description = "文件上传、下载、删除等操作")
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {
    
    private final FileService fileService;
    
    /**
     * 上传文件 - 需要登录
     */
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    @AuditLog(action = AuditLog.OperationType.UPLOAD, module = "文件管理", description = "上传文件")
    public Result<FileInfo> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) Long bizId
    ) {
        FileInfo fileInfo = fileService.uploadFile(file, category, bizType, bizId);
        return Result.success(fileInfo);
    }
    
    /**
     * 上传图片 - 需要登录
     */
    @Operation(summary = "上传图片")
    @PostMapping("/upload/image")
    @PreAuthorize("isAuthenticated()")
    @AuditLog(action = AuditLog.OperationType.UPLOAD, module = "文件管理", description = "上传图片")
    public Result<FileInfo> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) Long bizId
    ) {
        FileInfo fileInfo = fileService.uploadImage(file, category, bizType, bizId);
        return Result.success(fileInfo);
    }
    
    /**
     * 分页查询文件列表 - 需要登录
     */
    @Operation(summary = "分页查询文件列表")
    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    public Result<IPage<FileInfo>> getFilePage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) String keyword
    ) {
        IPage<FileInfo> result = fileService.getFilePage(page, size, category, bizType, keyword);
        return Result.success(result);
    }
    
    /**
     * 获取文件详情 - 需要登录
     */
    @Operation(summary = "获取文件详情")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<FileInfo> getFileById(
            @Parameter(description = "文件ID") @PathVariable Long id
    ) {
        FileInfo fileInfo = fileService.getFileById(id);
        return Result.success(fileInfo);
    }
    
    /**
     * 获取文件访问URL - 需要登录
     */
    @Operation(summary = "获取文件访问URL")
    @GetMapping("/{id}/url")
    @PreAuthorize("isAuthenticated()")
    public Result<String> getFileUrl(
            @Parameter(description = "文件ID") @PathVariable Long id
    ) {
        String url = fileService.getFileUrl(id);
        return Result.success(url);
    }
    
    /**
     * 删除文件 - 需要登录且为文件所有者
     */
    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @AuditLog(action = AuditLog.OperationType.DELETE, module = "文件管理", description = "删除文件")
    public Result<Void> deleteFile(
            @Parameter(description = "文件ID") @PathVariable Long id
    ) {
        fileService.deleteFile(id);
        return Result.success();
    }
    
    /**
     * 批量删除文件 - 需要登录
     */
    @Operation(summary = "批量删除文件")
    @DeleteMapping("/batch")
    @PreAuthorize("isAuthenticated()")
    @AuditLog(action = AuditLog.OperationType.DELETE, module = "文件管理", description = "批量删除文件")
    public Result<Void> deleteFiles(
            @RequestBody List<Long> ids
    ) {
        fileService.deleteFiles(ids);
        return Result.success();
    }
    
    /**
     * 下载文件 - 需要登录
     */
    @Operation(summary = "下载文件")
    @GetMapping("/download/{id}")
    @PreAuthorize("isAuthenticated()")
    @AuditLog(action = AuditLog.OperationType.DOWNLOAD, module = "文件管理", description = "下载文件")
    public ResponseEntity<byte[]> downloadFile(
            @Parameter(description = "文件ID") @PathVariable Long id
    ) {
        byte[] fileContent = fileService.downloadFile(id);
        FileInfo fileInfo = fileService.getFileById(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(fileInfo.getFileType()));
        headers.setContentDispositionFormData("attachment", fileInfo.getOriginalName());
        
        return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
    }
    
    /**
     * 获取我的文件列表 - 需要登录
     */
    @Operation(summary = "获取我的文件列表")
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public Result<IPage<FileInfo>> getMyFiles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        IPage<FileInfo> result = fileService.getUserFiles(page, size, null);
        return Result.success(result);
    }
    
    /**
     * 获取业务关联文件 - 需要登录
     */
    @Operation(summary = "获取业务关联文件")
    @GetMapping("/biz")
    @PreAuthorize("isAuthenticated()")
    public Result<List<FileInfo>> getBizFiles(
            @Parameter(description = "业务类型") @RequestParam String bizType,
            @Parameter(description = "业务ID") @RequestParam Long bizId
    ) {
        List<FileInfo> result = fileService.getBizFiles(bizType, bizId);
        return Result.success(result);
    }
}
