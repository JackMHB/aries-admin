package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysRole;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.service.ISysRoleService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色Controller
 * 继承BaseController获得基础的增删改查功能
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/roles")
@RequiredArgsConstructor
public class SysRoleController extends BaseController<SysRole, Long> {

    
    private final ISysRoleService sysRoleService;

    @Override
    public String permissionModule() {
        return "system:role";
    }

    // 继承BaseController后自动拥有基础的增删改查功能：
    // GET    /system/role/list           - 获取所有角色
    // GET    /system/role/{id}           - 根据ID获取角色
    // GET    /system/role/page           - 分页查询角色
    // POST   /system/role                - 新增角色
    // PUT    /system/role                - 更新角色
    // DELETE /system/role/{id}           - 删除角色
    // DELETE /system/role/batch          - 批量删除角色

    /**
     * 分页查询角色列表（重写BaseController方法以支持搜索条件）
     */
    @GetMapping
    public Result<Page<SysRole>> pageList(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "roleName", required = false) String roleName,
            @RequestParam(value = "roleCode", required = false) String roleCode,
            @RequestParam(value = "roleKey", required = false) String roleKey,
            @RequestParam(value = "status", required = false) Integer status) {

        // 构建查询条件
        SysRole queryCondition = new SysRole();
        queryCondition.setRoleName(roleName);
        queryCondition.setRoleCode(roleCode);
        queryCondition.setRoleKey(roleKey);
        queryCondition.setStatus(status);

        // 分页查询
        Page<SysRole> page = sysRoleService.selectRolePage(Page.of(current, size), queryCondition);
        return Result.success(page);
    }

    /**
     * 查询所有正常状态的角色
     */
    @GetMapping({"/optionselect", "/options", "/list"})
    public Result<List<SysRole>> optionselect() {
        List<SysRole> roles = sysRoleService.selectNormalRoles();
        return Result.success(roles);
    }

    // 基础的增删改查功能已由BaseController提供，这里只保留特有的业务方法

    /**
     * 修改角色状态
     */
    @PutMapping("/status")
    @OperationLog(title = "角色管理", businessType = BusinessType.UPDATE,
                  description = "修改角色状态，角色ID：#{#role.id}，状态：#{#role.status}")
    public Result<Void> changeStatus(@RequestBody SysRole role) {
        boolean result = sysRoleService.changeStatus(role.getId(), role.getStatus());
        return result ? Result.success() : Result.error("修改状态失败");
    }

    /**
     * 分配角色菜单权限
     */
    @PutMapping("/menus")
    @OperationLog(title = "角色管理", businessType = BusinessType.GRANT,
                  description = "分配角色菜单权限，角色ID：#{#role.id}")
    public Result<Void> authMenu(@RequestBody SysRole role) {
        boolean result = sysRoleService.assignMenus(role.getId(), role.getMenuIds().toArray(new Long[0]));
        return result ? Result.success() : Result.error("分配菜单权限失败");
    }

    /**
     * 分配角色数据权限
     */
    @PutMapping("/depts")
    @OperationLog(title = "角色管理", businessType = BusinessType.GRANT,
                  description = "分配角色数据权限，角色ID：#{#role.id}")
    public Result<Void> authDept(@RequestBody SysRole role) {
        boolean result = sysRoleService.assignDepts(role.getId(), role.getDeptIds().toArray(new Long[0]));
        return result ? Result.success() : Result.error("分配数据权限失败");
    }

    /**
     * 导出角色数据
     */
    @PostMapping("/export")
    @OperationLog(title = "角色管理", businessType = BusinessType.EXPORT, description = "导出角色数据")
    public Result<List<SysRole>> export(@RequestBody SysRole role) {
        List<SysRole> list = sysRoleService.exportRole(role);
        return Result.success(list);
    }

    /**
     * 校验角色编码是否唯一
     */
    @GetMapping("/check-role-code-unique")
    public Result<Boolean> checkRoleCodeUnique(
            @RequestParam String roleCode,
            @RequestParam(required = false) Long roleId) {
        boolean unique = sysRoleService.checkRoleCodeUnique(roleCode, roleId);
        return Result.success(unique);
    }

    /**
     * 校验角色权限字符是否唯一
     */
    @GetMapping("/check-role-key-unique")
    public Result<Boolean> checkRoleKeyUnique(
            @RequestParam String roleKey,
            @RequestParam(required = false) Long roleId) {
        boolean unique = sysRoleService.checkRoleKeyUnique(roleKey, roleId);
        return Result.success(unique);
    }

    /**
     * 根据ID删除角色（重写BaseController的方法）
     */
    @Override
    @DeleteMapping("/{id}")
    @OperationLog(title = "角色管理", businessType = BusinessType.DELETE,
                  description = "删除角色，角色ID：#{#id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean success = sysRoleService.deleteRoles(new Long[]{id});
        return Result.of(success, "删除成功", "删除失败");
    }

    /**
     * 批量删除角色（重写BaseController的方法）
     */
    @Override
    @DeleteMapping("/batch")
    @OperationLog(title = "角色管理", businessType = BusinessType.DELETE,
                  description = "批量删除角色，ID列表：#{#ids}")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        boolean success = sysRoleService.deleteRoles(ids.toArray(new Long[0]));
        return Result.of(success, "批量删除成功", "批量删除失败");
    }

    /**
     * 新增角色（重写BaseController的方法）
     */
    @PostMapping
    @OperationLog(title = "角色管理", businessType = BusinessType.INSERT,
                  description = "新增角色：#{#entity.roleName}")
    @Override
    public Result<Boolean> save(@Validated @RequestBody SysRole entity) {
        // 校验角色编码是否唯一
        if (!sysRoleService.checkRoleCodeUnique(entity.getRoleCode(), null)) {
            return Result.error("角色编码已存在，请重新输入");
        }
        // 校验角色权限字符串是否唯一
        if (!sysRoleService.checkRoleKeyUnique(entity.getRoleKey(), null)) {
            return Result.error("角色权限字符串已存在，请重新输入");
        }
        boolean success = sysRoleService.insertRole(entity);
        return Result.of(success, "新增成功", "新增失败");
    }

    /**
     * 修改角色（重写BaseController的方法）
     */
    @PutMapping
    @OperationLog(title = "角色管理", businessType = BusinessType.UPDATE,
                  description = "修改角色：#{#entity.roleName}")
    @Override
    public Result<Boolean> update(@Validated @RequestBody SysRole entity) {
        // 校验角色编码是否唯一
        if (!sysRoleService.checkRoleCodeUnique(entity.getRoleCode(), entity.getId())) {
            return Result.error("角色编码已存在，请重新输入");
        }
        // 校验角色权限字符串是否唯一
        if (!sysRoleService.checkRoleKeyUnique(entity.getRoleKey(), entity.getId())) {
            return Result.error("角色权限字符串已存在，请重新输入");
        }
        boolean success = sysRoleService.updateRole(entity);
        return Result.of(success, "修改成功", "修改失败");
    }

    /**
     * 刷新角色缓存
     */
    @DeleteMapping("/cache")
    @OperationLog(title = "角色管理", businessType = BusinessType.CLEAN, description = "刷新角色缓存")
    public Result<Void> refreshCache() {
        sysRoleService.refreshCache();
        return Result.success();
    }
}
