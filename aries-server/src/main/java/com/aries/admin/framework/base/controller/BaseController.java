package com.aries.admin.framework.base.controller;

import com.aries.admin.common.result.Result;
import com.aries.admin.framework.base.service.BaseService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

/**
 * 通用基础控制器（MyBatis-Plus 版）
 * 提供标准的增删改查功能；权限码由 BaseControllerPermissionAspect 按方法名映射
 *
 * <p>【强制】 注意：URL 风格与分页参数命名（current/size）将在 P2 RESTful 改造中统一调整（规范 9.1/9.3）。</p>
 *
 * @param <T>  实体类型
 * @param <ID> 主键类型
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
public abstract class BaseController<T, ID extends Serializable> {

    @Autowired
    protected BaseService<T> service;

    /**
     * 权限模块前缀，如 system:user
     */
    public abstract String permissionModule();

    /**
     * 获取所有记录
     *
     * @return 所有记录列表
     */
    @GetMapping("/all")
    public Result<List<T>> list() {
        List<T> list = service.list();
        return Result.success(list);
    }

    /**
     * 根据ID获取单条记录
     *
     * @param id 主键ID
     * @return 单条记录
     */
    @GetMapping("/{id}")
    public Result<T> getById(@PathVariable ID id) {
        T entity = service.getById(id);
        if (entity != null) {
            return Result.success(entity);
        } else {
            return Result.error("数据不存在");
        }
    }

    /**
     * 分页查询
     *
     * @param current 页码，默认1
     * @param size    每页大小，默认10
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<Page<T>> page(@RequestParam(defaultValue = "1") Integer current,
                        @RequestParam(defaultValue = "10") Integer size) {
        Page<T> page = service.page(new Page<>(current, size));
        return Result.success(page);
    }

    /**
     * 新增记录
     *
     * @param entity 实体对象
     * @return 是否成功
     */
    @PostMapping
    public Result<Boolean> save(@RequestBody T entity) {
        boolean success = service.save(entity);
        return Result.of(success, "新增成功", "新增失败");
    }

    /**
     * 批量新增
     *
     * @param entities 实体列表
     * @return 是否成功
     */
    @PostMapping("/batch")
    public Result<Boolean> saveBatch(@RequestBody List<T> entities) {
        boolean success = service.saveBatch(entities);
        return Result.of(success, "批量新增成功", "批量新增失败");
    }

    /**
     * 更新记录
     *
     * @param entity 实体对象
     * @return 是否成功
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody T entity) {
        boolean success = service.updateById(entity);
        return Result.of(success, "更新成功", "更新失败");
    }

    /**
     * 保存或更新（有ID则更新，无ID则新增）
     *
     * @param entity 实体对象
     * @return 是否成功
     */
    @PostMapping("/upsert")
    public Result<Boolean> saveOrUpdate(@RequestBody T entity) {
        boolean success = service.saveOrUpdate(entity);
        return Result.of(success, "保存成功", "保存失败");
    }

    /**
     * 根据ID删除
     *
     * @param id 主键ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable ID id) {
        boolean success = service.removeById(id);
        return Result.of(success, "删除成功", "删除失败");
    }

    /**
     * 批量删除
     *
     * @param ids ID列表
     * @return 是否成功
     */
    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<ID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        boolean success = service.removeByIds(ids);
        return Result.of(success, "批量删除成功", "批量删除失败");
    }

    /**
     * 获取总记录数
     *
     * @return 总记录数
     */
    @GetMapping("/count")
    public Result<Long> count() {
        long count = service.count();
        return Result.success(count);
    }
}
