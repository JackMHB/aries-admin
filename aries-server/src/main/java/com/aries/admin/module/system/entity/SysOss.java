package com.aries.admin.module.system.entity;

import com.aries.admin.framework.base.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 对象存储实体类
 *
 * @author Aries.wq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_oss")
public class SysOss extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("file_name")
    private String fileName;

    @TableField("original_name")
    private String originalName;

    @TableField("file_suffix")
    private String fileSuffix;

    @TableField("url")
    private String url;

    @TableField("size")
    private Long size;

    @TableField("config_key")
    private String configKey;

    @TableField("file_path")
    private String filePath;

    @TableField("content_type")
    private String contentType;

    @TableField("upload_id")
    private String uploadId;

    @TableField("upload_status")
    private Integer uploadStatus;

    @TableField("remark")
    private String remark;
}
