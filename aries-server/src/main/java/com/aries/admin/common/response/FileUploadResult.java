package com.aries.admin.common.response;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 文件上传结果
 *
 * @author Aries.wq
 */
@Data
@Accessors(chain = true)
public class FileUploadResult {

    private Long id;

    private String fileName;

    private String originalName;

    private String fileSuffix;

    private String url;

    private Long size;

    private String filePath;

    private String contentType;

    private String configKey;

    private Integer uploadStatus;
} 
