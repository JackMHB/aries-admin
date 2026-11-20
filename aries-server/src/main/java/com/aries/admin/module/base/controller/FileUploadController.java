package com.aries.admin.module.base.controller;

import com.aries.admin.common.util.UploadValidator;
import org.springframework.beans.factory.annotation.Value;
import lombok.RequiredArgsConstructor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.aries.admin.common.response.FileUploadResult;
import com.aries.admin.module.system.entity.SysOss;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.service.IFileUploadService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;



/**
 * 文件上传控制器
 *
 * @author Aries.wq
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileUploadController {

    // 上传白名单与大小上限（规范 10.5，aries 定义但从未接入的配置正式启用）
    @Value("${file.upload.allowed-types:jpg,jpeg,png,gif,bmp,doc,docx,xls,xlsx,ppt,pptx,pdf,txt,zip,rar}")
    private String allowedTypes;

    @Value("${file.upload.max-size:10485760}")
    private long maxSize;

    
    private final IFileUploadService fileUploadService;

    @PostMapping("/upload")
    @SaCheckPermission("system:file:upload")
    @OperationLog(title = "文件管理", businessType = BusinessType.UPLOAD,
            description = "上传文件：#{#file.originalFilename}", isSaveRequestData = false)
    public Result<FileUploadResult> upload(@RequestParam("file") MultipartFile file, @RequestParam(value = "configKey", required = false) String configKey) {

        if (file.isEmpty()) {
            log.warn("上传失败：文件为空");
            return Result.error("上传文件不能为空");
        }

                // 上传三重校验（规范 10.5：后缀白名单+魔数+大小）
        UploadValidator.validate(file, allowedTypes, maxSize);
log.info("开始上传文件: {}, 大小: {}, 配置: {}",
                file.getOriginalFilename(),
                file.getSize(),
                StringUtils.hasText(configKey) ? configKey : "默认配置");

        try {
            FileUploadResult result;
            if (StringUtils.hasText(configKey)) {
                result = fileUploadService.upload(file, configKey);
            } else {
                result = fileUploadService.upload(file);
            }
            log.info("文件上传成功: {}, URL: {}", file.getOriginalFilename(), result.getUrl());
            return Result.success("上传成功", result);
        } catch (Exception e) {
            log.error("文件上传失败: {}, 原因: {}", file.getOriginalFilename(), e.getMessage(), e);

            // 根据异常类型提供更具体的错误信息
            String errorMessage = "上传失败";
            if (e instanceof IOException) {
                errorMessage += ": 文件读写错误";
            } else if (e.getMessage().contains("配置不存在")) {
                errorMessage += ": 存储配置不存在或无效";
            } else if (e.getMessage().contains("权限")) {
                errorMessage += ": 存储权限不足";
            } else {
                errorMessage += ": " + e.getMessage();
            }

            return Result.error(errorMessage);
        }
    }

    
    @SaCheckPermission("system:file:delete")
    @DeleteMapping("/{id}")
    @OperationLog(title = "文件管理", businessType = BusinessType.DELETE,
            description = "删除文件，文件ID：#{#id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("开始删除文件, ID: {}", id);
        try {
            boolean success = fileUploadService.delete(id);
            if (success) {
                log.info("文件删除成功, ID: {}", id);
                return Result.success();
            } else {
                log.warn("文件删除失败, ID: {}, 可能文件不存在", id);
                return Result.error("删除失败，文件可能不存在");
            }
        } catch (Exception e) {
            log.error("删除文件失败, ID: {}, 原因: {}", id, e.getMessage(), e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    
    @SaCheckPermission("system:file:delete")
    @DeleteMapping("/batch")
    @OperationLog(title = "文件管理", businessType = BusinessType.DELETE,
            description = "批量删除文件，ID列表：#{#ids}")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("开始批量删除文件, IDs: {}", ids);
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的文件");
        }

        try {
            boolean success = fileUploadService.batchDelete(ids);
            if (success) {
                log.info("批量删除文件成功, IDs: {}", ids);
                return Result.success();
            } else {
                log.warn("批量删除文件部分失败, IDs: {}", ids);
                return Result.error("部分文件删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除文件失败, IDs: {}, 原因: {}", ids, e.getMessage(), e);
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/presigned-url")
    public Result<String> getPresignedUrl(@PathVariable Long id, @RequestParam(value = "expireTime", defaultValue = "3600") int expireTime) {
        log.info("开始获取文件预签名URL, ID: {}, 过期时间: {}秒", id, expireTime);
        try {
            String url = fileUploadService.getPresignedUrl(id, expireTime);
            if (url != null) {
                log.info("获取文件预签名URL成功, ID: {}", id);
                return Result.success("获取成功", url);
            } else {
                log.warn("获取文件预签名URL失败, ID: {}, 可能文件不存在", id);
                return Result.error("获取预签名URL失败，文件可能不存在");
            }
        } catch (Exception e) {
            log.error("获取文件预签名URL失败, ID: {}, 原因: {}", id, e.getMessage(), e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    @SaCheckPermission("system:file:list")
    @GetMapping("/page")
    public Result<Page<SysOss>> page(@RequestParam(value = "current", defaultValue = "1") long current, @RequestParam(value = "size", defaultValue = "10") long size, @RequestParam(value = "fileName", required = false) String fileName, @RequestParam(value = "configKey", required = false) String configKey, @RequestParam(value = "contentType", required = false) String contentType) {

        log.debug("查询文件列表, 页码: {}, 每页大小: {}, 文件名: {}, 配置: {}, 类型: {}",
                current, size, fileName, configKey, contentType);

        Page<SysOss> page = new Page<>(current, size);
        QueryWrapper queryWrapper = new QueryWrapper<>().eq("is_deleted", 0);

        if (StringUtils.hasText(fileName)) {
            queryWrapper.like("file_name", fileName);
        }
        if (StringUtils.hasText(configKey)) {
            queryWrapper.eq("config_key", configKey);
        }
        if (StringUtils.hasText(contentType)) {
            queryWrapper.like("content_type", contentType);
        }

        queryWrapper.orderByDesc("create_time");

        try {
            Page<SysOss> result = fileUploadService.selectFilePage(page, queryWrapper);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询文件列表失败, 原因: {}", e.getMessage(), e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    
    @GetMapping("/{id}")
    public Result<SysOss> getById(@PathVariable Long id) {
        log.debug("获取文件信息, ID: {}", id);
        try {
            SysOss file = fileUploadService.getFileById(id);
            if (file != null) {
                return Result.success("获取成功", file);
            } else {
                log.warn("文件不存在, ID: {}", id);
                return Result.error("文件不存在");
            }
        } catch (Exception e) {
            log.error("获取文件信息失败, ID: {}, 原因: {}", id, e.getMessage(), e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    @GetMapping("/types")
    public Result<Set<String>> getAvailableTypes() {
        log.debug("获取可用的上传策略类型");
        try {
            Set<String> types = fileUploadService.getAvailableTypes();
            return Result.success("获取成功", types);
        } catch (Exception e) {
            log.error("获取可用上传策略类型失败, 原因: {}", e.getMessage(), e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}
