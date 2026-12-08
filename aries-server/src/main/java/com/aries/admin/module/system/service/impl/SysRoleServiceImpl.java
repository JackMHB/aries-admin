package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.aries.admin.module.system.entity.SysRole;
import com.aries.admin.module.system.entity.SysRoleDept;
import com.aries.admin.module.system.entity.SysRoleMenu;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.module.system.mapper.SysRoleDeptMapper;
import com.aries.admin.module.system.mapper.SysRoleMapper;
import com.aries.admin.module.system.mapper.SysRoleMenuMapper;
import com.aries.admin.module.system.service.ISysRoleService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



/**
 * 系统角色Service实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries
 */
@Slf4j
@Service
@CacheConfig(cacheNames = "role")
@RequiredArgsConstructor
public class SysRoleServiceImpl extends BaseServiceImpl<SysRole> implements ISysRoleService {

    
    private final SysRoleMapper sysRoleMapper;

    
    private final SysRoleMenuMapper sysRoleMenuMapper;

    
    private final SysRoleDeptMapper sysRoleDeptMapper;

    @Override
    public SysRole selectByRoleCode(String roleCode) {
        return sysRoleMapper.selectByRoleCode(roleCode);
    }

    @Override
    public SysRole selectByRoleKey(String roleKey) {
        return sysRoleMapper.selectByRoleKey(roleKey);
    }

    @Override
    public SysRole selectRoleDetailById(Long roleId) {
        return sysRoleMapper.selectRoleDetailById(roleId);
    }

    @Override
    public Page<SysRole> selectRolePage(Page<SysRole> page, SysRole role) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(role.getRoleName())) {
            query.like("role_name", role.getRoleName());
        }
        if (StringUtils.hasText(role.getRoleCode())) {
            query.like("role_code", role.getRoleCode());
        }
        if (StringUtils.hasText(role.getRoleKey())) {
            query.like("role_key", role.getRoleKey());
        }
        if (role.getStatus() != null) {
            query.eq("status", role.getStatus());
        }

        query.orderByAsc("role_sort");
        query.orderByDesc("create_time");

        return this.page(page, query);
    }

    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        return sysRoleMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<SysRole> selectNormalRoles() {
        return sysRoleMapper.selectNormalRoles();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRole(SysRole role) {
        return this.save(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(SysRole role) {
        return this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRoles(Long[] roleIds) {
        if (roleIds == null || roleIds.length == 0) {
            return false;
        }

        try {
            for (Long roleId : roleIds) {
                // 先检查是否系统内置角色，避免删除系统角色
                SysRole role = this.getById(roleId);
                if (role != null && role.getIsSystem() != null && role.getIsSystem() == 1) {
                    throw new BusinessException("系统内置角色不能删除");
                }

                // 删除角色菜单关联
                QueryWrapper roleMenuQuery = new QueryWrapper<>()
                        .eq("role_id", roleId);
                sysRoleMenuMapper.delete(roleMenuQuery);

                // 删除角色部门关联
                QueryWrapper roleDeptQuery = new QueryWrapper<>()
                        .eq("role_id", roleId);
                sysRoleDeptMapper.delete(roleDeptQuery);

                // 设置删除时间
                SysRole deleteRole = new SysRole();
                deleteRole.setId(roleId);
                deleteRole.setDeleteTime(LocalDateTime.now());
                this.updateById(deleteRole);
            }

            // 批量逻辑删除角色
            return this.removeByIds(Arrays.asList(roleIds));
        } catch (BusinessException e) {
            log.error("删除角色失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除角色失败: {}", e.getMessage(), e);
            throw new BusinessException("删除角色失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeStatus(Long roleId, Integer status) {
        SysRole role = new SysRole();
        role.setId(roleId);
        role.setStatus(status);
        return this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignMenus(Long roleId, Long[] menuIds) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }

        try {
            // 删除角色原有菜单
            QueryWrapper queryWrapper = new QueryWrapper<>()
                    .eq("role_id", roleId);
            sysRoleMenuMapper.delete(queryWrapper);

            // 如果没有分配菜单，直接返回
            if (menuIds == null || menuIds.length == 0) {
                return true;
            }

            // 批量插入新的角色菜单关联
            List<SysRoleMenu> roleMenus = new ArrayList<>();
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenu.setCreateBy(roleId); // 当前登录用户ID，可从上下文获取
                roleMenus.add(roleMenu);
            }

            return Db.saveBatch(roleMenus);
        } catch (Exception e) {
            log.error("分配菜单失败: {}", e.getMessage(), e);
            throw new BusinessException("分配菜单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignDepts(Long roleId, Long[] deptIds) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }

        try {
            // 删除角色原有部门
            QueryWrapper queryWrapper = new QueryWrapper<>()
                    .eq("role_id", roleId);
            sysRoleDeptMapper.delete(queryWrapper);

            // 如果没有分配部门，直接返回
            if (deptIds == null || deptIds.length == 0) {
                return true;
            }

            // 批量插入新的角色部门关联
            List<SysRoleDept> roleDepts = new ArrayList<>();
            for (Long deptId : deptIds) {
                SysRoleDept roleDept = new SysRoleDept();
                roleDept.setRoleId(roleId);
                roleDept.setDeptId(deptId);
                roleDept.setCreateBy(roleId); // 当前登录用户ID，可从上下文获取
                roleDepts.add(roleDept);
            }

            return Db.saveBatch(roleDepts);
        } catch (Exception e) {
            log.error("分配部门失败: {}", e.getMessage(), e);
            throw new BusinessException("分配部门失败: " + e.getMessage());
        }
    }

    @Override
    public boolean checkRoleCodeUnique(String roleCode, Long roleId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("role_code", roleCode)
                .eq("is_deleted", 0);

        if (roleId != null) {
            query.ne("id", roleId);
        }

        return this.count(query) == 0;
    }

    @Override
    public boolean checkRoleKeyUnique(String roleKey, Long roleId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("role_key", roleKey)
                .eq("is_deleted", 0);

        if (roleId != null) {
            query.ne("id", roleId);
        }

        return this.count(query) == 0;
    }

    @Override
    public List<SysRole> exportRole(SysRole role) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(role.getRoleName())) {
            query.like("role_name", role.getRoleName());
        }
        if (role.getStatus() != null) {
            query.eq("status", role.getStatus());
        }

        return this.list(query);
    }

    @Override
    public List<SysRole> selectRolesByMenuId(Long menuId) {
        return sysRoleMapper.selectRolesByMenuId(menuId);
    }

    @Override
    public void refreshCache() {
        log.info("清空系统角色缓存");
        // @CacheEvict注解会自动清除sysRole缓存空间的所有数据
    }
}
