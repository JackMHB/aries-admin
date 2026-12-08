package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aries.admin.framework.base.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知可见范围（借鉴 SmartAdmin t_notice_visible_range）：data_type 1用户 2部门。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice_visible_range")
public class SysNoticeVisibleRange extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("notice_id")
    private Long noticeId;

    /** 范围数据类型 1用户 2部门 */
    @TableField("data_type")
    private Integer dataType;

    /** 用户ID或部门ID */
    @TableField("data_id")
    private Long dataId;
}
