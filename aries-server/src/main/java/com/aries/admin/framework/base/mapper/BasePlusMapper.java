package com.aries.admin.framework.base.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 增强版 BaseMapper（MyBatis-Plus 版）
 * 在 MP BaseMapper 基础上提供字符串列名的便捷方法（列名映射由 map-underscore-to-camel-case 保证）
 *
 * @param <T> 实体类型
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
public interface BasePlusMapper<T> extends BaseMapper<T> {

    /**
     * 根据列名和值查询单条记录
     *
     * @param columnName 列名（下划线）
     * @param value      值
     * @return 单条记录
     */
    default T selectOneByField(String columnName, Object value) {
        return selectOne(new QueryWrapper<T>().eq(columnName, value));
    }

    /**
     * 根据列名和值查询记录列表
     *
     * @param columnName 列名（下划线）
     * @param value      值
     * @return 记录列表
     */
    default List<T> selectListByField(String columnName, Object value) {
        return selectList(new QueryWrapper<T>().eq(columnName, value));
    }

    /**
     * 根据列名和值查询记录数量
     *
     * @param columnName 列名（下划线）
     * @param value      值
     * @return 记录数量
     */
    default Long selectCountByField(String columnName, Object value) {
        return selectCount(new QueryWrapper<T>().eq(columnName, value));
    }

    /**
     * 根据列名和值判断记录是否存在
     *
     * @param columnName 列名（下划线）
     * @param value      值
     * @return 是否存在
     */
    default boolean existsByField(String columnName, Object value) {
        Long count = selectCountByField(columnName, value);
        return count != null && count > 0;
    }

    /**
     * 根据列名和值删除记录
     *
     * @param columnName 列名（下划线）
     * @param value      值
     * @return 删除的记录数
     */
    default int deleteByField(String columnName, Object value) {
        return delete(new QueryWrapper<T>().eq(columnName, value));
    }

    /**
     * 根据列名和值列表查询记录
     *
     * @param columnName 列名（下划线）
     * @param values     值列表
     * @return 记录列表
     */
    default List<T> selectListByFieldIn(String columnName, List<?> values) {
        return selectList(new QueryWrapper<T>().in(columnName, values));
    }

    /**
     * 分页查询所有记录
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    default Page<T> selectPage(int pageNum, int pageSize) {
        return selectPage(new Page<>(pageNum, pageSize), new QueryWrapper<>());
    }

    /**
     * 模糊查询
     *
     * @param columnName 列名（下划线）
     * @param value      值（自动加 %）
     * @return 记录列表
     */
    default List<T> selectListByFieldLike(String columnName, String value) {
        return selectList(new QueryWrapper<T>().like(columnName, value));
    }

    /**
     * 根据列排序查询所有记录
     *
     * @param columnName 列名（下划线）
     * @param isAsc      是否升序
     * @return 记录列表
     */
    default List<T> selectListOrderBy(String columnName, boolean isAsc) {
        QueryWrapper<T> qw = new QueryWrapper<>();
        if (isAsc) {
            qw.orderByAsc(columnName);
        } else {
            qw.orderByDesc(columnName);
        }
        return selectList(qw);
    }

    /**
     * 查询最新的 N 条记录（按 ID 倒序）
     *
     * @param limit 记录数量
     * @return 记录列表
     */
    default List<T> selectLatest(int limit) {
        QueryWrapper<T> qw = new QueryWrapper<T>().orderByDesc("id").last("LIMIT " + limit);
        return selectList(qw);
    }
}
