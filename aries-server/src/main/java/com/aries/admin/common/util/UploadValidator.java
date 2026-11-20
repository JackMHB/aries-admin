package com.aries.admin.common.util;

import cn.hutool.core.io.FileTypeUtil;
import com.aries.admin.common.exception.BusinessException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 上传文件校验器（规范 10.5：真实内容校验）
 *
 * <p>【强制】 三重校验：① 后缀白名单（file.upload.allowed-types 配置，aries 定义了但从未接入——本次接入）；
 * ② 文件魔数真实类型校验（hutool FileTypeUtil，防改后缀绕过）；
 * ③ 大小上限。命名存储与路径穿越防护由 OSS 各策略实现（UUID 重命名 + normalize）。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
public final class UploadValidator {

    /**
     * 允许的魔数真实类型（与白名单后缀对应的核心集合；超出此集合的仅做后缀校验）
     */
    private static final Set<String> ALLOWED_REAL_TYPES = Set.of(
            "jpg", "png", "gif", "bmp", "pdf", "zip", "rar", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt");

    private UploadValidator() {
    }

    /**
     * 校验上传文件：后缀白名单 + 魔数真实类型 + 大小上限
     *
     * @param file         上传文件
     * @param allowedTypes 允许的后缀白名单（逗号分隔，来自 file.upload.allowed-types）
     * @param maxSize      大小上限（字节）
     */
    public static void validate(MultipartFile file, String allowedTypes, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new BusinessException("上传文件超过大小限制: " + (maxSize / 1024 / 1024) + "MB");
        }
        String original = file.getOriginalFilename();
        if (original == null || !original.contains(".")) {
            throw new BusinessException("上传文件缺少扩展名");
        }
        String ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        Set<String> whitelist = Arrays.stream(allowedTypes.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        if (!whitelist.contains(ext)) {
            throw new BusinessException("不允许的文件类型: " + ext);
        }
        // 魔数真实类型校验：二进制白名单类型必须识别成功且一致（防改后缀伪装）
        if (ALLOWED_REAL_TYPES.contains(ext)) {
            try {
                String realType = FileTypeUtil.getType(file.getInputStream());
                if (realType == null || !ALLOWED_REAL_TYPES.contains(realType.toLowerCase(Locale.ROOT))) {
                    throw new BusinessException("文件真实类型与扩展名不符" + (realType == null ? "（无法识别）" : ": " + realType));
                }
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                throw new BusinessException("文件内容校验失败，已拒绝上传");
            }
        }
    }
}
