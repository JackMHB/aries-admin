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
 * 应用心跳记录（借鉴 SmartAdmin t_heart_beat_record）：HeartbeatManager 周期上报，
 * 页面据此判断服务存活与运行时长。
 *
 * @author aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_heartbeat_record")
public class SysHeartbeatRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 应用名称（spring.application.name） */
    @TableField("project_path")
    private String projectPath;

    /** 服务器 IP */
    @TableField("server_ip")
    private String serverIp;

    /** 进程号 */
    @TableField("process_no")
    private Integer processNo;

    /** 进程启动时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("process_start_time")
    private LocalDateTime processStartTime;

    /** 心跳时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("heart_beat_time")
    private LocalDateTime heartBeatTime;
}
