package com.aries.admin.module.system.entity;

import com.aries.admin.framework.base.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 系统岗位实体类
 *
 * @author Aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_post")
public class SysPost extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("post_code")
    private String postCode;

    @TableField("post_name")
    private String postName;

    @TableField("post_sort")
    private Integer postSort;

    @TableField("status")
    private Integer status;

    @TableField("is_system")
    private Integer isSystem;

    @TableField("remark")
    private String remark;
}
