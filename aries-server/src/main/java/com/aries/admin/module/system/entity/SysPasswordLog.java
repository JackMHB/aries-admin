package com.aries.admin.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aries.admin.framework.base.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 密码修改历史（借鉴 SmartAdmin t_password_log）：只存 BCrypt 哈希不存明文，
 * "近 N 次密码不可重复"校验用 BCrypt.matches(newPassword, 历史哈希) 逐条验证。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_password_log")
public class SysPasswordLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    /** 旧密码哈希（首次设密时为空） */
    @TableField("old_hash")
    private String oldHash;

    /** 新密码哈希 */
    @TableField("new_hash")
    private String newHash;
}
