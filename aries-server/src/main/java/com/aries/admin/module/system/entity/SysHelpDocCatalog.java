package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aries.admin.framework.base.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 帮助文档目录（借鉴 SmartAdmin t_help_doc_catalog，树形）
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_help_doc_catalog")
public class SysHelpDocCatalog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("parent_id")
    private Long parentId;

    @TableField("sort")
    private Integer sort;

    /** 子目录（非表字段，树形输出） */
    @TableField(exist = false)
    private List<SysHelpDocCatalog> children;
}
