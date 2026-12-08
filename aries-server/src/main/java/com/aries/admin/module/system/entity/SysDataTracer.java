package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.aries.admin.framework.base.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 字段级数据变动记录（借鉴 SmartAdmin t_data_tracer）：content 为 diff 文本，
 * diff_old/diff_new 为全量快照（前端 diff 对照用）。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_data_tracer")
public class SysDataTracer extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务数据 ID */
    @TableField("data_id")
    private Long dataId;

    /** 业务类型（SysDataTracerTypeEnum） */
    @TableField("type")
    private Integer type;

    /** 变更内容（diff 文本，<br/> 分隔） */
    @TableField("content")
    private String content;

    /** 变更前快照 */
    @TableField("diff_old")
    private String diffOld;

    /** 变更后快照 */
    @TableField("diff_new")
    private String diffNew;

    /** 操作人 ID */
    @TableField("user_id")
    private Long userId;

    /** 操作人用户名（冗余快照） */
    @TableField("user_name")
    private String userName;

    /** 操作 IP */
    @TableField("ip")
    private String ip;
}
