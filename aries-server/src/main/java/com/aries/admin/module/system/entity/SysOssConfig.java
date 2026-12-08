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
 * OSS配置实体类
 *
 * @author Aries.wq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_oss_config")
public class SysOssConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("config_key")
    private String configKey;

    @TableField("access_key")
    private String accessKey;

    @TableField("secret_key")
    private String secretKey;

    @TableField("bucket_name")
    private String bucketName;

    @TableField("prefix")
    private String prefix;

    @TableField("endpoint")
    private String endpoint;

    @TableField("domain")
    private String domain;

    @TableField("is_https")
    private Integer isHttps;

    @TableField("region")
    private String region;

    @TableField("access_policy")
    private Integer accessPolicy;

    @TableField("status")
    private Integer status;

    @TableField("ext1")
    private String ext1;

    @TableField("remark")
    private String remark;
}
