package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aries.admin.framework.base.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 单号取号留痕（借鉴 SmartAdmin t_serial_number_record）：
 * 规则开启 trace_flag 时每次取号写一行，与领号同事务（序号回滚则留痕一并回滚）。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_serial_number_record")
public class SysSerialNumberRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务名称 */
    @TableField("business_name")
    private String businessName;

    /** 完整单号 */
    @TableField("serial_number")
    private String serialNumber;

    /** 取号人用户名（冗余快照：记录当时取号者，改名不影响历史；服务调用为空） */
    @TableField("user_name")
    private String userName;

    /** 取号人（服务/异步调用可为空） */
    @TableField("user_id")
    private Long userId;
}
