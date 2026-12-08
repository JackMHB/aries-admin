package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysUser;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.module.system.service.ISysUserService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统用户Controller
 * 继承BaseController获得基础的增删改查功能
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/users")
@RequiredArgsConstructor
public class SysUserController extends BaseController<SysUser, Long> {

    
    private final ISysUserService sysUserService;

    @Override
    public String permissionModule() {
        return "system:user";
    }

    // 继承BaseController后自动拥有基础的增删改查功能：
    // GET    /system/user/list           - 获取所有用户
    // GET    /system/user/{id}           - 根据ID获取用户
    // GET    /system/user/page           - 分页查询用户（重写以支持查询条件）
    // POST   /system/user                - 新增用户
    // PUT    /system/user                - 更新用户
    // DELETE /system/user/{id}           - 删除用户
    // DELETE /system/user/batch          - 批量删除用户

    // 基础的增删改查功能已由BaseController提供，这里重写部分方法以支持业务逻辑

    /**
     * 根据用户ID获取用户详细信息（重写BaseController的方法）
     */
    @Override
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.selectUserDetailById(id);
        if (user != null) {
            return Result.success(user);
        } else {
            return Result.error("用户不存在");
        }
    }

    /**
     * 新增用户（重写以设置默认密码）
     */
    @PostMapping
    @OperationLog(title = "用户管理", businessType = BusinessType.INSERT,
                  description = "新增用户：#{#entity.username}")
    public Result<Boolean> save(@RequestBody SysUser entity) {
        // 设置默认密码为123456
        // 凭据硬化（规范 10.3）：初始密码随机生成，成功提示中一次性下发给管理员（不落日志）
        String initialPassword = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        entity.setPassword(initialPassword);
        boolean success = sysUserService.insertUser(entity);
        return Result.of(success, success ? "新增成功，初始密码: " + initialPassword : "新增失败", "新增失败");
    }

    /**
     * 分页查询用户（重写以支持查询条件）
     */
    @GetMapping
    @SaCheckPermission("system:user:list")
    public Result<Page<SysUser>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Integer gender,
            @RequestParam(required = false) Integer status) {

        // 构造查询条件
        SysUser queryUser = new SysUser();
        queryUser.setUsername(username);
        queryUser.setNickname(nickname);
        queryUser.setPhone(phone);
        queryUser.setEmail(email);
        queryUser.setGender(gender);
        queryUser.setStatus(status);

        // 分页查询
        Page<SysUser> page = Page.of(current, size);
        Page<SysUser> result = sysUserService.selectUserPage(page, queryUser);

        return Result.success(result);
    }

    /**
     * 重置用户密码
     */
    @PutMapping("/password")
    @SaCheckPermission("system:user:resetPwd")
    @OperationLog(title = "用户管理", businessType = BusinessType.UPDATE,
                  description = "重置用户密码，用户ID：#{#user.id}")
    // @PreAuthorize("hasAuthority('system:user:resetPwd')")
    public Result<Void> resetPwd(@RequestBody SysUser user) {
        boolean result = sysUserService.resetPassword(user.getId(), user.getPassword());
        return result ? Result.success() : Result.error("重置密码失败");
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/status")
    @SaCheckPermission("system:user:edit")
    // @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> changeStatus(@RequestBody SysUser user) {
        boolean result = sysUserService.changeStatus(user.getId(), user.getStatus());
        return result ? Result.success() : Result.error("修改状态失败");
    }

    /**
     * 分配用户角色
     */
    @PutMapping("/roles")
    @SaCheckPermission("system:user:edit")
    // @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> authRole(@RequestBody SysUser user) {
        Long[] roleIds = user.getRoleIds().toArray(new Long[0]);
        boolean result = sysUserService.assignRoles(user.getId(), roleIds);
        return result ? Result.success() : Result.error("分配角色失败");
    }

    /**
     * 分配用户部门
     */
    @PutMapping("/depts")
    @SaCheckPermission("system:user:edit")
    // @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> authDept(@RequestBody SysUser user) {
        Long[] deptIds = user.getDeptIds().toArray(new Long[0]);
        // 默认第一个为主部门
        Long mainDeptId = deptIds.length > 0 ? deptIds[0] : null;
        boolean result = sysUserService.assignDepts(user.getId(), deptIds, mainDeptId);
        return result ? Result.success() : Result.error("分配部门失败");
    }

    /**
     * 分配用户岗位
     */
    @PutMapping("/posts")
    @SaCheckPermission("system:user:edit")
    // @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> authPost(@RequestBody SysUser user) {
        Long[] postIds = user.getPostIds().toArray(new Long[0]);
        boolean result = sysUserService.assignPosts(user.getId(), postIds);
        return result ? Result.success() : Result.error("分配岗位失败");
    }

    /**
     * 导出用户数据
     */
    @PostMapping("/export")
    @SaCheckPermission("system:user:export")
    // @PreAuthorize("hasAuthority('system:user:export')")
    public Result<List<SysUser>> export(@RequestBody SysUser user) {
        List<SysUser> list = sysUserService.exportUser(user);
        return Result.success(list);
    }

    /**
     * 导入用户数据
     */
    @PostMapping("/import")
    @SaCheckPermission("system:user:import")
    // @PreAuthorize("hasAuthority('system:user:import')")
    public Result<String> importData(
            @RequestBody List<SysUser> userList,
            @RequestParam(defaultValue = "false") boolean updateSupport) {
        String message = sysUserService.importUser(userList, updateSupport);
        return Result.success(message);
    }

    /**
     * 查询用户列表（/list 为兼容别名，返回启用用户全量——供下拉选择等场景）
     */
    @GetMapping("/list")
    @SaCheckPermission("system:user:list")
    public Result<List<SysUser>> listAll() {
        return Result.success(sysUserService.list());
    }

    /**
     * 校验用户名是否唯一
     */
    @GetMapping("/check-username-unique")
    @SaCheckPermission("system:user:query")
    public Result<Boolean> checkUsernameUnique(
            @RequestParam String username,
            @RequestParam(required = false) Long userId) {
        boolean unique = sysUserService.checkUsernameUnique(username, userId);
        return Result.success(unique);
    }

    /**
     * 校验邮箱是否唯一
     */
    @GetMapping("/check-email-unique")
    @SaCheckPermission("system:user:query")
    public Result<Boolean> checkEmailUnique(
            @RequestParam String email,
            @RequestParam(required = false) Long userId) {
        boolean unique = sysUserService.checkEmailUnique(email, userId);
        return Result.success(unique);
    }

    /**
     * 校验手机号是否唯一
     */
    @GetMapping("/check-phone-unique")
    @SaCheckPermission("system:user:query")
    public Result<Boolean> checkPhoneUnique(
            @RequestParam String phone,
            @RequestParam(required = false) Long userId) {
        boolean unique = sysUserService.checkPhoneUnique(phone, userId);
        return Result.success(unique);
    }

    /**
     * 根据ID删除用户（重写BaseController的方法）
     */
    @Override
    @DeleteMapping("/{id}")
    @OperationLog(title = "用户管理", businessType = BusinessType.DELETE,
                  description = "删除用户，用户ID：#{#id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean success = sysUserService.deleteUsers(new Long[]{id});
        return Result.of(success, "删除成功", "删除失败");
    }

    /**
     * 批量删除用户（重写BaseController的方法）
     */
    @Override
    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        boolean success = sysUserService.deleteUsers(ids.toArray(new Long[0]));
        return Result.of(success, "批量删除成功", "批量删除失败");
    }
}
