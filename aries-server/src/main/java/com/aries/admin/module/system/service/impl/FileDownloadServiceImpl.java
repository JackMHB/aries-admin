package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.common.response.FilePreviewInfo;
import com.aries.admin.module.system.entity.SysOss;
import com.aries.admin.module.system.entity.SysOssConfig;
import com.aries.admin.common.oss.factory.FileUploadStrategyFactory;
import com.aries.admin.common.oss.strategy.FileUploadStrategy;
import com.aries.admin.module.system.mapper.SysOssMapper;
import com.aries.admin.module.system.service.IFileDownloadService;
import com.aries.admin.module.system.service.ISysOssConfigService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;



/**
 * 文件下载服务实现类
 *
 * @author Aries.wq
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileDownloadServiceImpl implements IFileDownloadService {

    
    private final SysOssMapper sysOssMapper;

    
    private final ISysOssConfigService ossConfigService;

    
    private final FileUploadStrategyFactory strategyFactory;

    @Override
    public SysOss getFileInfo(Long fileId) {
        QueryWrapper queryWrapper = new QueryWrapper<>()
                .eq("id", fileId)
                .eq("is_deleted", 0);
        return sysOssMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadResult downloadFile(Long fileId) throws IOException {
        // 获取文件信息
        SysOss fileInfo = getFileInfo(fileId);
        if (fileInfo == null) {
            log.error("文件不存在, ID: {}", fileId);
            throw new IOException("文件不存在");
        }

        // 获取OSS配置
        SysOssConfig config = ossConfigService.selectConfigByKey(fileInfo.getConfigKey());
        if (config == null) {
            log.error("存储配置不存在: {}", fileInfo.getConfigKey());
            throw new IOException("存储配置不存在");
        }

        // 获取上传策略
        FileUploadStrategy strategy = strategyFactory.getStrategy(fileInfo.getConfigKey());

        // 获取文件流
        InputStream inputStream = strategy.getFileInputStream(fileInfo.getFilePath(), config);

        // 设置下载结果
        DownloadResult result = new DownloadResult();
        result.setInputStream(inputStream);
        return result;
    }

    @Override
    public FilePreviewInfo getPreviewInfo(Long fileId) throws IOException {
        // 获取文件信息
        SysOss fileInfo = getFileInfo(fileId);
        if (fileInfo == null) {
            log.error("文件不存在, ID: {}", fileId);
            throw new IOException("文件不存在");
        }

        // 获取OSS配置
        SysOssConfig config = ossConfigService.selectConfigByKey(fileInfo.getConfigKey());
        if (config == null) {
            log.error("存储配置不存在: {}", fileInfo.getConfigKey());
            throw new IOException("存储配置不存在");
        }

        // 获取上传策略
        FileUploadStrategy strategy = strategyFactory.getStrategy(fileInfo.getConfigKey());

        // 获取预览信息
        return strategy.getPreviewInfo(
            fileInfo.getFilePath(),
            fileInfo.getOriginalName(),
            fileInfo.getContentType(),
            fileInfo.getSize(),
            config
        );
    }
}
