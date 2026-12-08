package com.aries.admin.module.system.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.aries.admin.common.datatracer.annotation.DataTracerFieldDict;
import com.aries.admin.common.datatracer.annotation.DataTracerFieldLabel;
import com.aries.admin.common.json.DataMasking;
import com.aries.admin.common.json.DataMaskingType;
import com.aries.admin.framework.base.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统用户实体类
 *
 * @author Aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("password")
    @JsonIgnore
    private String password;

    @DataTracerFieldLabel("昵称")
    @TableField("nickname")
    private String nickname;

    /** 真实姓名（响应脱敏：王**） */
    @DataTracerFieldLabel("真实姓名")
    @DataMasking(DataMaskingType.CHINESE_NAME)
    @TableField("real_name")
    private String realName;

    /** 邮箱（响应脱敏：a***@qq.com） */
    @DataTracerFieldLabel("邮箱")
    @DataMasking(DataMaskingType.EMAIL)
    @TableField("email")
    private String email;

    /**
     * 手机号（响应脱敏：138****5678；脱敏由 Jackson 注解实现，不在 getter/setter 做——
     * getter 脱敏会经 MyBatis ognl 取值污染写入路径，setter 拦截会吞掉数据库回填值）
     */
    @DataMasking(DataMaskingType.PHONE)
    private String phone;

    @TableField("open_id")
    private String openId;

    @TableField("avatar")
    private String avatar;

    @TableField("gender")
    private Integer gender;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField("birthday")
    private LocalDate birthday;

    @DataTracerFieldLabel("状态")
    @DataTracerFieldDict(dictType = "sys_normal_disable")
    @TableField("status")
    private Integer status;

    @TableField("user_type")
    private Integer userType;

    @TableField("login_count")
    private Integer loginCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    @TableField("last_login_ip")
    private String lastLoginIp;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("password_update_time")
    private LocalDateTime passwordUpdateTime;

    @DataTracerFieldLabel("备注")
    @TableField("remark")
    private String remark;

    // 非数据库字段
    @TableField(exist = false)
    private List<SysRole> roles;

    @TableField(exist = false)
    private List<SysDept> depts;

    @TableField(exist = false)
    private List<SysPost> posts;

    @TableField(exist = false)
    private List<Long> roleIds;

    @TableField(exist = false)
    private List<Long> deptIds;

    @TableField(exist = false)
    private List<Long> postIds;

    @TableField(exist = false)
    private List<Map<String, Object>> routes;
}
