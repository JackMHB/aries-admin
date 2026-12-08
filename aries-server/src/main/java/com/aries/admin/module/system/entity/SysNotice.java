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
import java.util.List;

/**
 * 站内通知（借鉴 SmartAdmin t_notice，简化）：类型用字典 sys_notice_type，
 * 可见范围拆 sys_notice_visible_range，已读拆 sys_notice_view_record。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice")
public class SysNotice extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    @TableField("notice_type")
    private String noticeType;

    @TableField("content_md")
    private String contentMd;

    @TableField("content_html")
    private String contentHtml;

    /** 是否全员可见 */
    @TableField("all_visible_flag")
    private Boolean allVisibleFlag;

    /** 发布时间（到点可见） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("publish_time")
    private LocalDateTime publishTime;

    /** 状态 0已发布 1草稿 */
    @TableField("status")
    private Integer status;

    @TableField("page_view_count")
    private Integer pageViewCount;

    /** 可见范围（非表字段，管理端回显/保存用） */
    @TableField(exist = false)
    private List<SysNoticeVisibleRange> visibleRanges;
}
