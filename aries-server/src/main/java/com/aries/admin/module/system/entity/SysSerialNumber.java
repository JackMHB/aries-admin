package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aries.admin.framework.base.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 单号生成规则（借鉴 SmartAdmin t_serial_number）：
 * format 占位符 [yyyy][mm][dd] 为日期，[n...]（n 重复）为数字位数；
 * rule_type 控制数字部分的周期重置：none 永不重置 / year 年 / month 月 / day 日。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_serial_number")
public class SysSerialNumber extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务名称（唯一） */
    @TableField("business_name")
    private String businessName;

    /** 格式：[yyyy][mm][dd] 日期，[nnnn] 4 位数字 */
    @TableField("format")
    private String format;

    /** 周期规则：none/year/month/day */
    @TableField("rule_type")
    private String ruleType;

    /** 初始值 */
    @TableField("init_number")
    private Long initNumber;

    /** 步长随机增量上限（0 表示固定步长 1） */
    @TableField("step_random_range")
    private Integer stepRandomRange;

    /** 取号留痕开关（0 否 1 是；留痕时每次取号写入 sys_serial_number_record） */
    @TableField("trace_flag")
    private Integer traceFlag;

    /** 上次产生的数字部分 */
    @TableField("last_number")
    private Long lastNumber;

    /** 上次产生时间 */
    @TableField("last_time")
    private LocalDateTime lastTime;

    @TableField("remark")
    private String remark;

    /** 试生成结果（非表字段） */
    @JsonIgnore
    @TableField(exist = false)
    private String previewNumber;
}
