package com.aries.admin.module.system.controller;

import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysDept;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.service.ISysDeptService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统部门Controller
 * 继承BaseController获得基础的增删改查功能
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/depts")
@AllArgsConstructor
public class SysDeptController extends BaseController<SysDept, Long> {

    private final ISysDeptService sysDeptService;

    @Override
    public String permissionModule() {
        return "system:dept";
    }

    // 继承BaseController后自动拥有基础的增删改查功能：
    // GET    /system/dept/list           - 获取所有部门
    // GET    /system/dept/{id}           - 根据ID获取部门
    // GET    /system/dept/page           - 分页查询部门
    // POST   /system/dept                - 新增部门
    // PUT    /system/dept                - 更新部门
    // DELETE /system/dept/{id}           - 删除部门
    // DELETE /system/dept/batch          - 批量删除部门

    /**
     * 新增部门（重写BaseController的方法）
     */
    @PostMapping
    @OperationLog(title = "部门管理", businessType = BusinessType.INSERT,
                  description = "新增部门：#{#entity.deptName}")
    @Override
    public Result<Boolean> save(@RequestBody SysDept entity) {
        // 校验部门编码是否唯一
        if (!sysDeptService.checkDeptCodeUnique(entity.getDeptCode(), null)) {
            return Result.error("部门编码已存在，请重新输入");
        }
        // 校验部门名称是否唯一
        if (!sysDeptService.checkDeptNameUnique(entity.getDeptName(), null)) {
            return Result.error("部门名称已存在，请重新输入");
        }
        boolean success = sysDeptService.insertDept(entity);
        return Result.of(success, "新增成功", "新增失败");
    }

    /**
     * 修改部门（重写BaseController的方法）
     */
    @PutMapping
    @OperationLog(title = "部门管理", businessType = BusinessType.UPDATE,
                  description = "修改部门：#{#entity.deptName}")
    @Override
    public Result<Boolean> update(@RequestBody SysDept entity) {
        // 校验部门编码是否唯一
        if (!sysDeptService.checkDeptCodeUnique(entity.getDeptCode(), entity.getId())) {
            return Result.error("部门编码已存在，请重新输入");
        }
        // 校验部门名称是否唯一
        if (!sysDeptService.checkDeptNameUnique(entity.getDeptName(), entity.getId())) {
            return Result.error("部门名称已存在，请重新输入");
        }
        boolean success = sysDeptService.updateDept(entity);
        return Result.of(success, "修改成功", "修改失败");
    }

    /**
     * 批量删除部门（重写BaseController的方法）
     *
     * @param ids ID列表
     * @return 删除结果
     */
    @Override
    @DeleteMapping("/batch")
    @OperationLog(title = "部门管理", businessType = BusinessType.DELETE,
                  description = "批量删除部门，ID列表：#{#ids}")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }

        // 检查每个部门是否可以删除
        for (Long id : ids) {
            // 检查是否有子部门
            if (sysDeptService.hasChildDept(id)) {
                return Result.error("部门ID:" + id + "存在子部门，不能删除");
            }

            // 检查是否有关联用户
            if (sysDeptService.hasAssociatedUser(id)) {
                return Result.error("部门ID:" + id + "存在关联用户，不能删除");
            }
        }

        Long[] deptIds = ids.toArray(new Long[0]);
        boolean success = sysDeptService.deleteDepts(deptIds);
        return Result.of(success, "批量删除成功", "批量删除失败");
    }

    /**
     * 根据ID删除部门（重写BaseController的方法）
     *
     * @param id 主键ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    @OperationLog(title = "部门管理", businessType = BusinessType.DELETE,
                  description = "删除部门，ID：#{#id}")
    @Override
    public Result<Boolean> deleteById(@PathVariable Long id) {
        // 检查是否有子部门
        if (sysDeptService.hasChildDept(id)) {
            return Result.error("存在子部门，不能删除");
        }
        // 检查是否有关联用户
        if (sysDeptService.hasAssociatedUser(id)) {
            return Result.error("部门存在关联用户，不能删除");
        }
        boolean success = sysDeptService.deleteDeptById(id);
        return Result.of(success, "删除成功", "删除失败");
    }

    /**
     * 查询部门树结构
     */
    @GetMapping({"/tree", "/list"})
    public Result<List<Map<String, Object>>> tree(
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status) {

        // 如果有搜索条件，返回扁平列表；否则返回树形结构
        List<SysDept> depts;
        if (deptName != null || status != null) {
            SysDept searchDept = new SysDept();
            searchDept.setDeptName(deptName);
            searchDept.setStatus(status);
            depts = sysDeptService.selectDeptList(searchDept);
        } else {
            depts = sysDeptService.selectDeptTree();
        }

        // 转换为前端需要的格式
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysDept dept : depts) {
            Map<String, Object> map = new HashMap<>();
            // 保留所有原始属性
            map.put("id", dept.getId());
            map.put("label", dept.getDeptName()); // 添加label作为显示名称
            map.put("deptName", dept.getDeptName());
            map.put("deptCode", dept.getDeptCode());
            map.put("parentId", dept.getParentId());
            map.put("pId", dept.getParentId());
            map.put("orderNum", dept.getOrderNum());
            map.put("leader", dept.getLeader());
            map.put("phone", dept.getPhone());
            map.put("email", dept.getEmail());
            map.put("status", dept.getStatus());
            map.put("createTime", dept.getCreateTime());
            map.put("createBy", dept.getCreateBy());
            map.put("updateTime", dept.getUpdateTime());
            map.put("updateBy", dept.getUpdateBy());
            map.put("isSystem", dept.getIsSystem());
            map.put("remark", dept.getRemark());

            if (dept.getChildren() != null && !dept.getChildren().isEmpty()) {
                map.put("children", convertDeptTreeListToMap(dept.getChildren()));
            }
            result.add(map);
        }

        return Result.success(result);
    }

    /**
     * 递归转换部门树为Map
     */
    private List<Map<String, Object>> convertDeptTreeListToMap(List<SysDept> deptList) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysDept dept : deptList) {
            Map<String, Object> map = new HashMap<>();
            // 保留所有原始属性
            map.put("id", dept.getId());
            map.put("label", dept.getDeptName()); // 添加label作为显示名称
            map.put("deptName", dept.getDeptName());
            map.put("deptCode", dept.getDeptCode());
            map.put("parentId", dept.getParentId());
            map.put("pId", dept.getParentId());
            map.put("orderNum", dept.getOrderNum());
            map.put("leader", dept.getLeader());
            map.put("phone", dept.getPhone());
            map.put("email", dept.getEmail());
            map.put("status", dept.getStatus());
            map.put("createTime", dept.getCreateTime());
            map.put("createBy", dept.getCreateBy());
            map.put("updateTime", dept.getUpdateTime());
            map.put("updateBy", dept.getUpdateBy());
            map.put("isSystem", dept.getIsSystem());
            map.put("remark", dept.getRemark());

            if (dept.getChildren() != null && !dept.getChildren().isEmpty()) {
                map.put("children", convertDeptTreeListToMap(dept.getChildren()));
        }
            result.add(map);
        }
        return result;
    }

    /**
     * 根据用户ID查询部门
     */
    @GetMapping("/user/{userId}")
    public Result<List<SysDept>> getDeptsByUserId(@PathVariable Long userId) {
        List<SysDept> depts = sysDeptService.selectDeptsByUserId(userId);
        return Result.success(depts);
    }

    /**
     * 根据角色ID查询部门
     */
    @GetMapping("/role/{roleId}")
    public Result<List<SysDept>> getDeptsByRoleId(@PathVariable Long roleId) {
        List<SysDept> depts = sysDeptService.selectDeptsByRoleId(roleId);
        return Result.success(depts);
    }

    /**
     * 校验部门编码是否唯一
     */
    @GetMapping("/check-dept-code-unique")
    public Result<Boolean> checkDeptCodeUnique(
            @RequestParam String deptCode,
            @RequestParam(required = false) Long deptId) {
        boolean unique = sysDeptService.checkDeptCodeUnique(deptCode, deptId);
        return Result.success(unique);
    }

    /**
     * 校验部门名称是否唯一
     */
    @GetMapping("/check-dept-name-unique")
    public Result<Boolean> checkDeptNameUnique(
            @RequestParam String deptName,
            @RequestParam(required = false) Long deptId) {
        boolean unique = sysDeptService.checkDeptNameUnique(deptName, deptId);
        return Result.success(unique);
    }

    /**
     * 刷新部门缓存
     */
    @DeleteMapping("/cache")
    @OperationLog(title = "部门管理", businessType = BusinessType.CLEAN, description = "刷新部门缓存")
    public Result<Void> refreshCache() {
        sysDeptService.refreshCache();
        return Result.success();
    }
}
