package com.anti.fraud.modules.file.service.impl;

import com.anti.fraud.modules.file.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传服务实现（安全增强版）
 * <p>
 * 安全特性：
 * 1. 文件大小限制
 * 2. 扩展名白名单校验
 * 3. 文件头（魔数）真实类型校验（防扩展名绕过）
 * 4. 随机文件名，避免路径遍历攻击
 * 5. 日志记录便于审计
 * </p>
 */
@Service
@Slf4j
public class FileUploadServiceImpl implements FileUploadService {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.prefix}")
    private String uploadPrefix;
    
    @Value("${file.upload.max-size}")
    private long maxSize;
    
    @Value("${file.upload.allowed-types}")
    private String allowedTypes;
    
    // 文件头魔数映射（十六进制）- 用于校验真实文件类型
    private static final Map<String, Set<String>> FILE_MAGIC_NUMBERS = new HashMap<>();
    
    static {
        // 图片文件
        Set<String> imageMagic = new HashSet<>();
        imageMagic.add("FFD8FF"); // JPG/JPEG
        imageMagic.add("89504E47"); // PNG
        imageMagic.add("47494638"); // GIF
        imageMagic.add("424D"); // BMP
        FILE_MAGIC_NUMBERS.put("jpg", imageMagic);
        FILE_MAGIC_NUMBERS.put("jpeg", imageMagic);
        FILE_MAGIC_NUMBERS.put("png", imageMagic);
        FILE_MAGIC_NUMBERS.put("gif", imageMagic);
        FILE_MAGIC_NUMBERS.put("bmp", imageMagic);
        
        // 文档文件
        Set<String> docMagic = new HashSet<>();
        docMagic.add("D0CF11E0"); // DOC/XLS/PPT (OLE2)
        docMagic.add("504B0304"); // DOCX/XLSX/PPTX/PDF (ZIP格式)
        FILE_MAGIC_NUMBERS.put("doc", docMagic);
        FILE_MAGIC_NUMBERS.put("docx", docMagic);
        FILE_MAGIC_NUMBERS.put("xls", docMagic);
        FILE_MAGIC_NUMBERS.put("xlsx", docMagic);
        FILE_MAGIC_NUMBERS.put("ppt", docMagic);
        FILE_MAGIC_NUMBERS.put("pptx", docMagic);
        
        // PDF文件
        Set<String> pdfMagic = new HashSet<>();
        pdfMagic.add("25504446"); // %PDF
        FILE_MAGIC_NUMBERS.put("pdf", pdfMagic);
        
        // 文本文件（无固定魔数，放宽校验）
        Set<String> txtMagic = new HashSet<>();
        txtMagic.add("EFBBBF"); // UTF-8 BOM
        FILE_MAGIC_NUMBERS.put("txt", txtMagic);
    }
    
    @Override
    public Map<String, String> uploadFile(MultipartFile file, String module) throws IOException {
        // 1. 验证文件大小
        if (file.getSize() > maxSize) {
            throw new IOException("文件大小超出限制: " + maxSize / 1024 / 1024 + "MB");
        }
        
        // 2. 获取并验证文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IOException("文件名为空");
        }
        
        // 3. 验证文件扩展名（白名单）
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!allowedTypes.contains(fileType)) {
            throw new IOException("不支持的文件类型: " + fileType);
        }
        
        // 4. 【关键安全增强】验证文件头（魔数），防止扩展名绕过
        validateFileMagicNumber(file, fileType);
        
        // 5. 防止路径遍历攻击：使用UUID生成随机文件名
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String fileName = UUID.randomUUID().toString() + "." + fileType;
        String relativePath = module + "/" + datePath + "/" + fileName;
        String fullPath = uploadPath + "/" + relativePath;
        
        // 6. 创建目录（确保在上传根目录内）
        File directory = new File(fullPath).getParentFile();
        if (!directory.getCanonicalPath().startsWith(new File(uploadPath).getCanonicalPath())) {
            throw new IOException("非法的文件路径");
        }
        if (!directory.exists()) {
            directory.mkdirs();
        }
        
        // 7. 保存文件
        Path path = Paths.get(fullPath);
        Files.write(path, file.getBytes());
        
        // 8. 生成访问URL
        String fileUrl = uploadPrefix + "/" + relativePath;
        
        // 返回结果
        Map<String, String> result = new HashMap<>();
        result.put("filePath", relativePath);
        result.put("fileUrl", fileUrl);
        result.put("fileName", originalFilename);
        result.put("fileSize", String.valueOf(file.getSize()));
        
        log.info("文件上传成功: {} -> {} ({} bytes)", originalFilename, fileUrl, file.getSize());
        return result;
    }
    
    /**
     * 验证文件魔数（真实文件类型）
     * 防止通过修改扩展名上传恶意文件（如把.php改成.jpg上传）
     */
    private void validateFileMagicNumber(MultipartFile file, String fileType) throws IOException {
        byte[] header = new byte[8];
        try (InputStream is = file.getInputStream()) {
            int read = is.read(header);
            if (read < 2) {
                throw new IOException("文件内容过短，可能为空文件");
            }
        }
        
        // 转换为十六进制字符串
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < Math.min(8, header.length); i++) {
            hex.append(String.format("%02X", header[i]));
        }
        String fileHeader = hex.toString();
        
        // 获取该扩展名对应的魔数集合
        Set<String> allowedMagic = FILE_MAGIC_NUMBERS.get(fileType.toLowerCase());
        
        // 如果该类型没有定义魔数校验（如txt），或魔数匹配，则放行
        if (allowedMagic == null || allowedMagic.isEmpty()) {
            log.debug("文件类型 {} 无魔数校验规则，跳过校验", fileType);
            return;
        }
        
        // 检查文件头是否匹配任一允许的魔数
        boolean isValid = false;
        for (String magic : allowedMagic) {
            if (fileHeader.startsWith(magic)) {
                isValid = true;
                break;
            }
        }
        
        if (!isValid) {
            log.warn("文件魔数校验失败: 扩展名={}, 文件头={}", fileType, fileHeader);
            throw new IOException("文件内容与扩展名不匹配，请检查文件真实性");
        }
        
        log.debug("文件魔数校验通过: 扩展名={}, 文件头={}", fileType, fileHeader);
    }
    
    @Override
    public Map<String, String>[] uploadFiles(MultipartFile[] files, String module) throws IOException {
        Map<String, String>[] results = new Map[files.length];
        for (int i = 0; i < files.length; i++) {
            results[i] = uploadFile(files[i], module);
        }
        return results;
    }
    
    @Override
    public boolean deleteFile(String filePath) {
        try {
            // 防止路径遍历攻击
            String fullPath = uploadPath + "/" + filePath;
            Path path = Paths.get(fullPath);
            
            // 确保删除的文件在上传目录内
            if (!path.toFile().getCanonicalPath().startsWith(new File(uploadPath).getCanonicalPath())) {
                log.warn("尝试删除非法路径的文件: {}", filePath);
                return false;
            }
            
            boolean deleted = Files.deleteIfExists(path);
            if (deleted) {
                log.info("文件删除成功: {}", filePath);
            }
            return deleted;
        } catch (IOException e) {
            log.error("文件删除失败: {}", filePath, e);
            return false;
        }
    }
}
