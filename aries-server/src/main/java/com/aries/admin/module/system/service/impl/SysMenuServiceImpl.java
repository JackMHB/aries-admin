package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysMenu;
import com.aries.admin.module.system.mapper.SysMenuMapper;
import com.aries.admin.module.system.mapper.SysRoleMenuMapper;
import com.aries.admin.module.system.service.ISysMenuService;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.ArrayList;



/**
 * 系统菜单Service实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends BaseServiceImpl<SysMenu> implements ISysMenuService {

    
    private final SysMenuMapper sysMenuMapper;

    
    private final SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public SysMenu selectByMenuCode(String menuCode) {
        return sysMenuMapper.selectByMenuCode(menuCode);
    }

    @Override
    public SysMenu selectByPerms(String perms) {
        return sysMenuMapper.selectByPerms(perms);
    }

    @Override
    public Page<SysMenu> selectMenuPage(Page<SysMenu> page, SysMenu menu) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(menu.getMenuName())) {
            query.like("menu_name", menu.getMenuName());
        }
        if (StringUtils.hasText(menu.getMenuCode())) {
            query.like("menu_code", menu.getMenuCode());
        }
        if (StringUtils.hasText(menu.getMenuType())) {
            query.eq("menu_type", menu.getMenuType());
        }
        if (menu.getStatus() != null) {
            query.eq("status", menu.getStatus());
        }
        if (menu.getParentId() != null) {
            query.eq("parent_id", menu.getParentId());
        }

        query.orderByAsc("parent_id", "order_num");

        return this.page(page, query);
    }

    @Override
    public List<SysMenu> selectMenusByUserId(Long userId) {
        return sysMenuMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<SysMenu> selectMenusByRoleId(Long roleId) {
        return sysMenuMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public List<SysMenu> selectNormalMenus() {
        return sysMenuMapper.selectNormalMenus();
    }

    @Override
    public List<SysMenu> selectChildrenByParentId(Long parentId) {
        return sysMenuMapper.selectChildrenByParentId(parentId);
    }

    @Override
    public List<SysMenu> selectMenuTree() {
        // 获取所有菜单数据
        List<SysMenu> allMenus = sysMenuMapper.selectMenuTree();

        // 构建树形结构
        return buildMenuTree(allMenus, 0L);
    }

    /**
     * 构建菜单树形结构
     *
     * @param menus 所有菜单列表
     * @param parentId 父菜单ID
     * @return 树形菜单列表
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> treeMenus = new ArrayList<>();

        for (SysMenu menu : menus) {
            if (menu.getParentId() != null && menu.getParentId().equals(parentId)) {
                // 递归查找子菜单
                List<SysMenu> children = buildMenuTree(menus, menu.getId());
                menu.setChildren(children);
                treeMenus.add(menu);
            }
        }

        return treeMenus;
    }

    @Override
    public List<String> selectPermsByUserId(Long userId) {
        return sysMenuMapper.selectPermsByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertMenu(SysMenu menu) {
        return this.save(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMenu(SysMenu menu) {
        return this.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMenuById(Long menuId) {
        // 检查是否有子菜单
        if (hasChildMenu(menuId)) {
            return false;
        }

        // 删除角色-菜单关联关系
        QueryWrapper queryRoleMenu = new QueryWrapper<>()
                .eq("menu_id", menuId);
        sysRoleMenuMapper.delete(queryRoleMenu);

        // 删除菜单
        return this.removeById(menuId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMenus(Long[] menuIds) {
        if (menuIds == null || menuIds.length == 0) {
            return false;
        }

        // 依次删除每个菜单及其关联数据
        for (Long menuId : menuIds) {
            if (!deleteMenuById(menuId)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean hasChildMenu(Long menuId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("parent_id", menuId)
                .eq("is_deleted", 0);

        return this.count(query) > 0;
    }

    @Override
    public boolean checkMenuCodeUnique(String menuCode, Long menuId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("menu_code", menuCode)
                .eq("is_deleted", 0);

        if (menuId != null) {
            query.ne("id", menuId);
        }

        return this.count(query) == 0;
    }

    @Override
    public boolean checkPermsUnique(String perms, Long menuId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("perms", perms)
                .eq("is_deleted", 0);

        if (menuId != null) {
            query.ne("id", menuId);
        }

        return this.count(query) == 0;
    }

    @Override
    public void refreshCache() {
        log.info("清空系统菜单缓存");
        // @CacheEvict注解会自动清除sysMenu缓存空间的所有数据
    }
}
