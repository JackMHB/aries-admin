package com.aries.admin.framework.base.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体类（MyBatis-Plus 版）
 * 包含公共字段：创建时间、更新时间、创建人、更新人、删除标记、删除时间
 *
 * <p>审计字段（createTime/updateTime/createBy/updateBy）由
 * {@link com.aries.admin.config.AriesMetaObjectHandler} 统一填充（规范 5.2）。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Data
@Accessors(chain = true)
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 更新人
     */
    private Long updateBy;

    /**
     * 是否删除：0-否，1-是（逻辑删除，规范 4.4：唯一索引必须包含 is_deleted）
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 删除时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deleteTime;
}
