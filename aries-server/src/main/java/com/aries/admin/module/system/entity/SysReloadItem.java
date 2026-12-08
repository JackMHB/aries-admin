package com.aries.admin.module.system.entity;

import com.aries.admin.framework.base.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 配置热更新项（借鉴 SmartAdmin t_reload_item）：tag 对应 SmartReloadCommand，
 * identification 为触发标识（时间戳），last_result 记录最近一次执行结果。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_reload_item")
public class SysReloadItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 热更新项标识（与 SmartReloadCommand.tag() 一致） */
    @TableField("tag")
    private String tag;

    /** 热更新项名称（页面展示） */
    @TableField("item_name")
    private String itemName;

    /** 可选参数 */
    @TableField("args")
    private String args;

    /** 触发标识（每次执行更新为时间戳） */
    @TableField("identification")
    private String identification;

    /** 最近一次执行结果 */
    @TableField("last_result")
    private String lastResult;

    /** 命令是否已注册在线（非表字段，列表查询时填充） */
    @TableField(exist = false)
    private Boolean registered;
}
