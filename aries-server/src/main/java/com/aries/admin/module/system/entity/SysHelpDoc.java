package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aries.admin.framework.base.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帮助文档（借鉴 SmartAdmin t_help_doc）：Markdown 源 + 渲染 HTML 双存。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_help_doc")
public class SysHelpDoc extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("catalog_id")
    private Long catalogId;

    @TableField("title")
    private String title;

    @TableField("content_md")
    private String contentMd;

    @TableField("content_html")
    private String contentHtml;

    @TableField("sort")
    private Integer sort;

    @TableField("page_view_count")
    private Integer pageViewCount;

    @TableField("user_view_count")
    private Integer userViewCount;
}
