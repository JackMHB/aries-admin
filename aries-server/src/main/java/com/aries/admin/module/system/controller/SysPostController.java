package com.aries.admin.module.system.controller;

import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysPost;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.service.ISysPostService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统岗位Controller
 * 继承BaseController获得基础的增删改查功能
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/posts")
@AllArgsConstructor
public class SysPostController extends BaseController<SysPost, Long> {

    private final ISysPostService sysPostService;

    @Override
    public String permissionModule() {
        return "system:post";
    }

    // 继承BaseController后自动拥有基础的增删改查功能：
    // GET    /system/post/list           - 获取所有岗位
    // GET    /system/post/{id}           - 根据ID获取岗位
    // GET    /system/post/page           - 分页查询岗位
    // POST   /system/post                - 新增岗位
    // PUT    /system/post                - 更新岗位
    // DELETE /system/post/{id}           - 删除岗位
    // DELETE /system/post/batch          - 批量删除岗位

    /**
     * 分页条件查询岗位
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param postName 岗位名称
     * @param postCode 岗位编码
     * @param status   状态
     * @return 分页结果
     */
    @GetMapping
    public Result<Page<SysPost>> pageList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String postName,
            @RequestParam(required = false) String postCode,
            @RequestParam(required = false) Integer status) {

        // 创建查询条件
        SysPost post = new SysPost();
        post.setPostName(postName);
        post.setPostCode(postCode);
        post.setStatus(status);

        // 创建分页对象
        Page<SysPost> page = new Page<>(pageNum, pageSize);

        // 调用服务层方法进行查询
        Page<SysPost> postPage = sysPostService.selectPostPage(page, post);

        return Result.success(postPage);
    }

    /**
     * 查询所有正常状态的岗位
     */
    @GetMapping({"/optionselect", "/options", "/list"})
    public Result<List<SysPost>> optionselect() {
        List<SysPost> posts = sysPostService.selectNormalPosts();
        return Result.success(posts);
    }

    /**
     * 根据用户ID查询岗位
     */
    @GetMapping("/user/{userId}")
    public Result<List<SysPost>> getPostsByUserId(@PathVariable Long userId) {
        List<SysPost> posts = sysPostService.selectPostsByUserId(userId);
        return Result.success(posts);
    }

    /**
     * 导出岗位数据
     */
    @PostMapping("/export")
    @OperationLog(title = "岗位管理", businessType = BusinessType.EXPORT, description = "导出岗位数据")
    public Result<List<SysPost>> export(@RequestBody SysPost post) {
        List<SysPost> list = sysPostService.exportPost(post);
        return Result.success(list);
    }

    /**
     * 校验岗位编码是否唯一
     */
    @GetMapping("/check-post-code-unique")
    public Result<Boolean> checkPostCodeUnique(
            @RequestParam String postCode,
            @RequestParam(required = false) Long postId) {
        boolean unique = sysPostService.checkPostCodeUnique(postCode, postId);
        return Result.success(unique);
    }

    /**
     * 校验岗位名称是否唯一
     */
    @GetMapping("/check-post-name-unique")
    public Result<Boolean> checkPostNameUnique(
            @RequestParam String postName,
            @RequestParam(required = false) Long postId) {
        boolean unique = sysPostService.checkPostNameUnique(postName, postId);
        return Result.success(unique);
    }

    /**
     * 根据ID获取岗位（使用缓存）
     */
    @GetMapping("/cache/{id}")
    public Result<SysPost> getPostByIdWithCache(@PathVariable Long id) {
        SysPost post = sysPostService.getPostById(id);
        return Result.success(post);
    }

    /**
     * 新增岗位（重写BaseController的方法）
     *
     * @param entity 岗位信息
     * @return 是否成功
     */
    @PostMapping
    @OperationLog(title = "岗位管理", businessType = BusinessType.INSERT,
                  description = "新增岗位：#{#entity.postName}")
    @Override
    public Result<Boolean> save(@RequestBody SysPost entity) {
        boolean success = sysPostService.save(entity);
        return Result.of(success, "新增成功", "新增失败");
    }

    /**
     * 修改岗位（重写BaseController的方法）
     *
     * @param entity 岗位信息
     * @return 是否成功
     */
    @PutMapping
    @OperationLog(title = "岗位管理", businessType = BusinessType.UPDATE,
                  description = "修改岗位：#{#entity.postName}")
    @Override
    public Result<Boolean> update(@RequestBody SysPost entity) {
        boolean success = sysPostService.updateById(entity);
        return Result.of(success, "修改成功", "修改失败");
    }

    /**
     * 修改岗位状态
     */
    @PutMapping("/status")
    @OperationLog(title = "岗位管理", businessType = BusinessType.UPDATE,
                  description = "修改岗位状态，ID：#{#post.id}，状态：#{#post.status}")
    public Result<Void> changeStatus(@RequestBody SysPost post) {
        sysPostService.updateById(post);
        return Result.success();
    }

    /**
     * 批量删除岗位（重写BaseController的方法）
     *
     * @param ids ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @OperationLog(title = "岗位管理", businessType = BusinessType.DELETE,
                  description = "批量删除岗位，ID列表：#{#ids}")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        Long[] postIds = ids.toArray(new Long[0]);
        boolean success = sysPostService.deletePosts(postIds);
        return Result.of(success, "批量删除成功", "批量删除失败");
    }

    /**
     * 根据ID删除岗位（重写BaseController的方法）
     *
     * @param id 主键ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    @OperationLog(title = "岗位管理", businessType = BusinessType.DELETE,
                  description = "删除岗位，ID：#{#id}")
    @Override
    public Result<Boolean> deleteById(@PathVariable Long id) {
        boolean success = sysPostService.deletePostById(id);
        return Result.of(success, "删除成功", "删除失败");
    }
}
