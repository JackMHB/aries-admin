package com.aries.admin.module.system.entity;

import com.aries.admin.framework.base.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 系统菜单实体类
 *
 * @author Aries
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("parent_id")
    private Long parentId;

    @TableField("menu_name")
    private String menuName;

    @TableField("menu_code")
    private String menuCode;

    @TableField("menu_type")
    private String menuType;

    @TableField("route_name")
    private String routeName;

    @TableField("route_path")
    private String routePath;

    @TableField("component")
    private String component;

    @TableField("redirect")
    private String redirect;

    @TableField("query_param")
    private String queryParam;

    @TableField("is_frame")
    private Integer isFrame;

    @TableField("is_cache")
    private Integer isCache;

    @TableField("menu_type_flag")
    private String menuTypeFlag;

    @TableField("visible")
    private Integer visible;

    @TableField("status")
    private Integer status;

    @TableField("perms")
    private String perms;

    @TableField("icon")
    private String icon;

    @TableField("order_num")
    private Integer orderNum;

    @TableField("is_system")
    private Integer isSystem;

    @TableField("remark")
    private String remark;

    // 非数据库字段
    @TableField(exist = false)
    private List<SysMenu> children;

    @TableField(exist = false)
    private String parentName;
}
