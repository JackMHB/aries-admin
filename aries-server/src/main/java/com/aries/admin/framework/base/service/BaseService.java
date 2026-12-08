package com.aries.admin.framework.base.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 通用服务接口（MyBatis-Plus 版）
 * 定义基础增删改查契约，由 {@link com.aries.admin.framework.base.service.impl.BaseServiceImpl} 实现
 *
 * @param <T> 实体类型
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
public interface BaseService<T> {

    /**
     * 新增
     *
     * @param entity 实体
     * @return 是否成功
     */
    boolean save(T entity);

    /**
     * 批量新增
     *
     * @param entityList 实体列表
     * @return 是否成功
     */
    boolean saveBatch(Collection<T> entityList);

    /**
     * 新增或更新（有 ID 则更新）
     *
     * @param entity 实体
     * @return 是否成功
     */
    boolean saveOrUpdate(T entity);

    /**
     * 批量新增或更新
     *
     * @param entityList 实体列表
     * @return 是否成功
     */
    boolean saveOrUpdateBatch(Collection<T> entityList);

    /**
     * 按 ID 删除（逻辑删除，同时回填 delete_time）
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(Serializable id);

    /**
     * 按 ID 批量删除
     *
     * @param idList 主键列表
     * @return 是否成功
     */
    boolean removeByIds(Collection<? extends Serializable> idList);

    /**
     * 按 ID 更新
     *
     * @param entity 实体
     * @return 是否成功
     */
    boolean updateById(T entity);

    /**
     * 按条件更新
     *
     * @param entity        实体（非空字段生效）
     * @param updateWrapper 条件
     * @return 是否成功
     */
    boolean update(T entity, Wrapper<T> updateWrapper);

    /**
     * 按 ID 查询
     *
     * @param id 主键
     * @return 实体
     */
    T getById(Serializable id);

    /**
     * 按 ID 批量查询
     *
     * @param idList 主键列表
     * @return 实体列表
     */
    List<T> listByIds(Collection<? extends Serializable> idList);

    /**
     * 查询全部
     *
     * @return 实体列表
     */
    List<T> list();

    /**
     * 按条件查询
     *
     * @param queryWrapper 条件
     * @return 实体列表
     */
    List<T> list(Wrapper<T> queryWrapper);

    /**
     * 分页查询
     *
     * @param page 分页参数
     * @return 分页结果
     */
    Page<T> page(Page<T> page);

    /**
     * 按条件分页查询
     *
     * @param page         分页参数
     * @param queryWrapper 条件
     * @return 分页结果
     */
    Page<T> page(Page<T> page, Wrapper<T> queryWrapper);

    /**
     * 总数
     *
     * @return 总数
     */
    long count();

    /**
     * 按条件计数
     *
     * @param queryWrapper 条件
     * @return 数量
     */
    long count(Wrapper<T> queryWrapper);

    /**
     * 按条件删除
     *
     * @param queryWrapper 条件
     * @return 是否成功
     */
    boolean remove(Wrapper<T> queryWrapper);

    /**
     * 按条件查单条
     *
     * @param queryWrapper 条件
     * @return 实体
     */
    T getOne(Wrapper<T> queryWrapper);

    /**
     * 获取底层 Mapper
     *
     * @return BaseMapper
     */
    com.baomidou.mybatisplus.core.mapper.BaseMapper<T> getMapper();
}
