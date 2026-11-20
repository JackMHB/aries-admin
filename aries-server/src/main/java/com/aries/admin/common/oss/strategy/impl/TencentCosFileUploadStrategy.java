package com.aries.admin.common.oss.strategy.impl;

import com.aries.admin.common.response.FilePreviewInfo;
import com.aries.admin.common.response.FileUploadResult;
import com.aries.admin.common.oss.strategy.FileUploadStrategy;
import com.aries.admin.common.util.FileUtils;
import com.aries.admin.module.system.entity.SysOssConfig;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.GeneratePresignedUrlRequest;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;

/**
 * 腾讯云 COS 文件上传策略
 */
@Slf4j
@Component
public class TencentCosFileUploadStrategy implements FileUploadStrategy {

    @Override
    public String getType() {
        return "cos";
    }

    @Override
    public FileUploadResult upload(MultipartFile file, SysOssConfig config) {
        COSClient cosClient = null;
        try {
            cosClient = createClient(config);
            String originalName = file.getOriginalFilename();
            String fileName = generateFileName(originalName);
            String objectName = buildObjectName(fileName, config);

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            PutObjectRequest putRequest = new PutObjectRequest(
                    config.getBucketName(), objectName, file.getInputStream(), metadata);
            cosClient.putObject(putRequest);

            return new FileUploadResult()
                    .setFileName(fileName)
                    .setOriginalName(originalName)
                    .setFileSuffix(FileUtils.getFileExtension(originalName))
                    .setUrl(buildAccessUrl(config, objectName))
                    .setSize(file.getSize())
                    .setFilePath(objectName)
                    .setContentType(file.getContentType())
                    .setConfigKey(config.getConfigKey())
                    .setUploadStatus(1);
        } catch (Exception e) {
            log.error("腾讯云COS上传失败", e);
            throw new RuntimeException("腾讯云COS上传失败: " + e.getMessage());
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }

    @Override
    public FileUploadResult upload(InputStream inputStream, String fileName, String contentType, SysOssConfig config) {
        COSClient cosClient = null;
        try {
            cosClient = createClient(config);
            String objectName = buildObjectName(fileName, config);
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            cosClient.putObject(new PutObjectRequest(config.getBucketName(), objectName, inputStream, metadata));
            return new FileUploadResult()
                    .setFileName(fileName)
                    .setOriginalName(fileName)
                    .setFileSuffix(FileUtils.getFileExtension(fileName))
                    .setUrl(buildAccessUrl(config, objectName))
                    .setFilePath(objectName)
                    .setContentType(contentType)
                    .setConfigKey(config.getConfigKey())
                    .setUploadStatus(1);
        } catch (Exception e) {
            throw new RuntimeException("腾讯云COS上传失败: " + e.getMessage());
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }

    @Override
    public boolean delete(String fileName, SysOssConfig config) {
        COSClient cosClient = null;
        try {
            cosClient = createClient(config);
            cosClient.deleteObject(config.getBucketName(), fileName);
            return true;
        } catch (Exception e) {
            log.error("腾讯云COS删除失败", e);
            return false;
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }

    @Override
    public String getPresignedUrl(String fileName, SysOssConfig config, int expireTime) {
        COSClient cosClient = null;
        try {
            cosClient = createClient(config);
            Date expiration = new Date(System.currentTimeMillis() + expireTime * 1000L);
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                    config.getBucketName(), fileName, HttpMethodName.GET);
            request.setExpiration(expiration);
            URL url = cosClient.generatePresignedUrl(request);
            return url.toString();
        } catch (Exception e) {
            throw new RuntimeException("获取COS预签名URL失败: " + e.getMessage());
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }

    @Override
    public InputStream getFileInputStream(String fileName, SysOssConfig config) throws IOException {
        try {
            COSClient cosClient = createClient(config);
            return cosClient.getObject(config.getBucketName(), fileName).getObjectContent();
        } catch (Exception e) {
            throw new IOException("获取COS文件流失败: " + e.getMessage(), e);
        }
    }

    @Override
    public FilePreviewInfo getPreviewInfo(String fileName, String originalName, String contentType, long size, SysOssConfig config) {
        String url = StringUtils.hasText(config.getDomain())
                ? buildAccessUrl(config, fileName)
                : getPresignedUrl(fileName, config, 600);
        FilePreviewInfo info = new FilePreviewInfo()
                .setPreviewUrl(url)
                .setContentType(contentType)
                .setOriginalName(originalName)
                .setSize(size);
        if (contentType != null && contentType.startsWith("image/")) {
            info.setPreviewType(1);
        } else if (contentType != null && contentType.contains("pdf")) {
            info.setPreviewType(3);
        } else {
            info.setPreviewType(0);
        }
        return info;
    }

    private COSClient createClient(SysOssConfig config) {
        COSCredentials cred = new BasicCOSCredentials(config.getAccessKey(), config.getSecretKey());
        String region = StringUtils.hasText(config.getRegion()) ? config.getRegion() : "ap-guangzhou";
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        return new COSClient(cred, clientConfig);
    }

    private String generateFileName(String originalName) {
        String ext = FileUtils.getFileExtension(originalName);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return StringUtils.hasText(ext) ? uuid + "." + ext : uuid;
    }

    private String buildObjectName(String fileName, SysOssConfig config) {
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String prefix = StringUtils.hasText(config.getPrefix()) ? config.getPrefix().replaceAll("^/+|/+$", "") + "/" : "";
        return prefix + datePath + "/" + fileName;
    }

    private String buildAccessUrl(SysOssConfig config, String objectName) {
        if (StringUtils.hasText(config.getDomain())) {
            String domain = config.getDomain().replaceAll("/+$", "");
            return domain + "/" + objectName;
        }
        String protocol = Integer.valueOf(1).equals(config.getIsHttps()) ? "https" : "http";
        String region = StringUtils.hasText(config.getRegion()) ? config.getRegion() : "ap-guangzhou";
        return protocol + "://" + config.getBucketName() + ".cos." + region + ".myqcloud.com/" + objectName;
    }
}
