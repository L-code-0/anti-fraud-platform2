package com.anti.fraud.modules.file.service.impl;

import com.anti.fraud.common.exception.BusinessException;
import com.anti.fraud.common.utils.SecurityUtils;
import com.anti.fraud.modules.file.entity.FileInfo;
import com.anti.fraud.modules.file.mapper.FileInfoMapper;
import com.anti.fraud.modules.file.service.FileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 文件管理服务实现类 - 安全增强版
 * 增加了文件内容检测（MIME类型魔数校验）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    
    private final FileInfoMapper fileInfoMapper;
    
    @Value("${file.upload.path:/tmp/uploads}")
    private String uploadPath;
    
    @Value("${file.access.url:/api/file/download}")
    private String accessUrl;
    
    // 文件类型魔数检测
    private final Tika tika = new Tika();
    
    // 允许的文件MIME类型白名单 - 安全增强
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            // 图片类型
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            // 文档类型
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain",
            "text/html",
            "text/markdown"
    );
    
    // 允许的文件扩展名白名单 - 安全增强
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp",
            "pdf", "doc", "docx", "xls", "xlsx", "txt", "html", "md"
    );
    
    // 图片类型（用于uploadImage方法）
    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final Set<String> VIDEO_TYPES = Set.of("video/mp4", "video/webm", "video/ogg");
    private static final Set<String> DOCUMENT_TYPES = Set.of(
            "application/pdf", "application/msword", 
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain", "text/html", "text/markdown"
    );
    
    // 文件大小限制 - 安全增强：减小限制
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB（原100MB）
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB
    
    @Override
    @Transactional
    public FileInfo uploadFile(MultipartFile file, String category, String bizType, Long bizId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        
        Long userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserName();
        
        // 获取文件信息
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }
        
        // 安全修复：获取安全扩展名
        String extension = getSafeExtension(originalName);
        
        // 安全修复：通过魔数检测文件真实类型
        String realMimeType = detectMimeType(file);
        if (!ALLOWED_MIME_TYPES.contains(realMimeType)) {
            throw new BusinessException("不支持的文件类型，仅允许上传图片、文档等常见文件格式");
        }
        
        long fileSize = file.getSize();
        
        // 安全修复：严格校验文件大小
        if (fileSize > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小超出限制（最大10MB）");
        }
        
        // 判断文件类型
        if (category == null) {
            category = determineCategory(realMimeType);
        }
        
        // 计算MD5
        String md5 = calculateMd5(file);
        
        // 检查是否已存在相同文件（去重）
        FileInfo existingFile = fileInfoMapper.selectByMd5(md5);
        if (existingFile != null) {
            log.info("文件已存在，复用: {}", existingFile.getFilePath());
            return existingFile;
        }
        
        // 安全修复：按日期分目录存储，防止目录过于臃肿
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        // 安全修复：使用安全扩展名
        String storedFileName = uuid + "." + extension;
        String relativePath = category + "/" + datePath + "/" + storedFileName;
        String fullPath = uploadPath + "/" + relativePath;
        
        // 安全修复：创建目录并保存文件（防止路径穿越）
        try {
            Path path = Paths.get(fullPath).normalize();
            // 确保路径不包含 .. 等路径穿越字符
            if (path.normalize().toString().contains("..")) {
                throw new BusinessException("文件名包含非法字符");
            }
            Files.createDirectories(path.getParent());
            file.transferTo(path.toFile());
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException("文件上传失败");
        }
        
        // 保存文件信息
        FileInfo fileInfo = new FileInfo();
        fileInfo.setFileName(storedFileName);
        fileInfo.setOriginalName(originalName);
        fileInfo.setFileSize(fileSize);
        fileInfo.setFileType(realMimeType); // 使用魔数检测的真实类型
        fileInfo.setExtension(extension);
        fileInfo.setFilePath(relativePath);
        fileInfo.setFileUrl(accessUrl + "/" + storedFileName);
        fileInfo.setCategory(category);
        fileInfo.setUploadUserId(userId);
        fileInfo.setUploadUserName(userName);
        fileInfo.setBizType(bizType);
        fileInfo.setBizId(bizId);
        fileInfo.setStorageType("local");
        fileInfo.setMd5(md5);
        fileInfo.setStatus(1);
        fileInfo.setDownloadCount(0);
        fileInfo.setCreateTime(LocalDate.now().atStartOfDay());
        fileInfo.setUpdateTime(LocalDate.now().atStartOfDay());
        
        fileInfoMapper.insert(fileInfo);
        
        log.info("文件上传成功: {}, 用户: {}, 真实类型: {}", originalName, userName, realMimeType);
        return fileInfo;
    }
    
    @Override
    @Transactional
    public FileInfo uploadImage(MultipartFile file, String category, String bizType, Long bizId) {
        String contentType = file.getContentType();
        if (contentType == null || !IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException("仅支持上传图片文件（jpg、png、gif、webp）");
        }
        
        // 验证图片大小（最大5MB）
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException("图片大小不能超过5MB");
        }
        
        return uploadFile(file, "image", bizType, bizId);
    }
    
    @Override
    public IPage<FileInfo> getFilePage(Integer page, Integer size, String category, String bizType, String keyword) {
        Page<FileInfo> pageParam = new Page<>(page, size);
        return fileInfoMapper.selectFilePage(pageParam, category, bizType, keyword);
    }
    
    @Override
    public FileInfo getFileById(Long id) {
        FileInfo fileInfo = fileInfoMapper.selectById(id);
        if (fileInfo == null) {
            throw new BusinessException("文件不存在");
        }
        return fileInfo;
    }
    
    @Override
    public String getFileUrl(Long id) {
        FileInfo fileInfo = getFileById(id);
        return fileInfo.getFileUrl();
    }
    
    @Override
    @Transactional
    public void deleteFile(Long id) {
        FileInfo fileInfo = getFileById(id);
        
        // 检查权限
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("请先登录后再操作");
        }
        if (!userId.equals(fileInfo.getUploadUserId())) {
            throw new BusinessException("无权删除他人上传的文件");
        }
        
        // 删除物理文件
        String fullPath = uploadPath + "/" + fileInfo.getFilePath();
        try {
            Files.deleteIfExists(Paths.get(fullPath));
        } catch (IOException e) {
            log.warn("物理文件删除失败: {}", fullPath);
        }
        
        // 删除数据库记录
        fileInfoMapper.deleteById(id);
        log.info("文件删除成功: {}", fileInfo.getOriginalName());
    }
    
    @Override
    @Transactional
    public void deleteFiles(List<Long> ids) {
        for (Long id : ids) {
            deleteFile(id);
        }
    }
    
    @Override
    public byte[] downloadFile(Long id) {
        FileInfo fileInfo = getFileById(id);
        
        // 增加下载次数
        fileInfo.setDownloadCount(fileInfo.getDownloadCount() + 1);
        fileInfoMapper.updateById(fileInfo);
        
        // 读取文件
        String fullPath = uploadPath + "/" + fileInfo.getFilePath();
        try {
            return Files.readAllBytes(Paths.get(fullPath));
        } catch (IOException e) {
            log.error("文件读取失败", e);
            throw new BusinessException("文件读取失败");
        }
    }
    
    @Override
    public IPage<FileInfo> getUserFiles(Integer page, Integer size, Long userId) {
        if (userId == null) {
            userId = SecurityUtils.getCurrentUserId();
        }
        Page<FileInfo> pageParam = new Page<>(page, size);
        return fileInfoMapper.selectByUserId(pageParam, userId);
    }
    
    @Override
    public List<FileInfo> getBizFiles(String bizType, Long bizId) {
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileInfo::getBizType, bizType)
               .eq(FileInfo::getBizId, bizId)
               .eq(FileInfo::getStatus, 1)
               .orderByDesc(FileInfo::getCreateTime);
        return fileInfoMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional
    public void updateFileStatus(Long id, Integer status) {
        FileInfo fileInfo = getFileById(id);
        fileInfo.setStatus(status);
        fileInfo.setUpdateTime(LocalDate.now().atStartOfDay());
        fileInfoMapper.updateById(fileInfo);
    }

    @Override
    @Transactional
    public List<FileInfo> batchUploadFiles(MultipartFile[] files, String category, String bizType, Long bizId) {
        if (files == null || files.length == 0) {
            throw new BusinessException("上传文件不能为空");
        }
        
        // 安全修复：限制批量上传数量
        if (files.length > 10) {
            throw new BusinessException("批量上传文件数量不能超过10个");
        }

        List<FileInfo> fileInfos = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                FileInfo fileInfo = uploadFile(file, category, bizType, bizId);
                fileInfos.add(fileInfo);
            }
        }

        if (fileInfos.isEmpty()) {
            throw new BusinessException("没有有效的文件可上传");
        }

        log.info("批量上传文件成功，共上传 {} 个文件", fileInfos.size());
        return fileInfos;
    }
    
    /**
     * 安全修复：获取安全的文件扩展名
     * 通过白名单校验
     */
    private String getSafeExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }
        
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex <= 0 || dotIndex >= filename.length() - 1) {
            throw new BusinessException("文件名格式不正确");
        }
        
        String extension = filename.substring(dotIndex + 1).toLowerCase();
        
        // 白名单校验
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持的文件后缀，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS));
        }
        
        return extension;
    }
    
    /**
     * 安全修复：通过魔数检测文件真实MIME类型
     * 使用Apache Tika进行文件内容检测
     */
    private String detectMimeType(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            String mimeType = tika.detect(bytes);
            log.debug("文件魔数检测结果: {}", mimeType);
            return mimeType != null ? mimeType : "application/octet-stream";
        } catch (Exception e) {
            log.warn("文件类型检测失败: {}", e.getMessage());
            // 返回默认类型，但后续仍会被白名单拦截
            return "application/octet-stream";
        }
    }
    
    /**
     * 判断文件分类
     */
    private String determineCategory(String contentType) {
        if (contentType == null) {
            return "other";
        }
        if (IMAGE_TYPES.contains(contentType)) {
            return "image";
        }
        if (VIDEO_TYPES.contains(contentType)) {
            return "video";
        }
        if (DOCUMENT_TYPES.contains(contentType)) {
            return "document";
        }
        return "other";
    }
    
    /**
     * 计算文件MD5
     */
    private String calculateMd5(MultipartFile file) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(file.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            log.error("计算MD5失败", e);
            throw new BusinessException("文件处理失败");
        }
    }
}
