package com.aries.admin.framework.base.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.framework.base.service.BaseService;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 极简 CRUD 服务实现基类（MyBatis-Plus 版）
 * 通过反射自动注入 Mapper，只需要实现接口即可
 *
 * <p>逻辑删除语义：removeById/removeByIds 先回填 delete_time 再执行 @TableLogic 删除。</p>
 *
 * @param <T> 实体类型
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j

public class BaseServiceImpl<T> implements BaseService<T> {

    
    @Autowired
    private ApplicationContext applicationContext;

    private BaseMapper<T> baseMapper;
    private Class<T> entityClass;

    /**
     * 初始化：解析实体泛型并按 Bean 名称定位 Mapper
     */
    @PostConstruct
    @SuppressWarnings("unchecked")
    private void init() {
        Type[] interfaces = getClass().getGenericInterfaces();
        for (Type anInterface : interfaces) {
            if (anInterface instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) anInterface;
                Type rawType = parameterizedType.getRawType();
                if (rawType instanceof Class && BaseService.class.isAssignableFrom((Class<?>) rawType)) {
                    Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
                    if (actualTypeArguments.length > 0) {
                        entityClass = (Class<T>) actualTypeArguments[0];
                        break;
                    }
                }
            }
        }

        if (entityClass == null) {
            Type superClass = getClass().getGenericSuperclass();
            if (superClass instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) superClass;
                Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
                if (actualTypeArguments.length > 0) {
                    entityClass = (Class<T>) actualTypeArguments[0];
                }
            }
        }

        if (entityClass != null) {
            String mapperBeanName = getMapperBeanName(entityClass);
            try {
                baseMapper = (BaseMapper<T>) applicationContext.getBean(mapperBeanName);
            } catch (Exception e) {
                Map<String, BaseMapper> mappers = applicationContext.getBeansOfType(BaseMapper.class);
                for (BaseMapper mapper : mappers.values()) {
                    baseMapper = (BaseMapper<T>) mapper;
                    break;
                }
                if (baseMapper == null) {
                    throw new RuntimeException("无法找到对应的 Mapper: " + mapperBeanName + ", 请确保 Mapper 已正确配置");
                }
            }
        } else {
            throw new RuntimeException("无法获取实体类型，请检查泛型参数配置");
        }
    }

    private String getMapperBeanName(Class<T> entityClass) {
        String entityName = entityClass.getSimpleName();
        return Character.toLowerCase(entityName.charAt(0)) + entityName.substring(1) + "Mapper";
    }

    @Override
    public boolean save(T entity) {
        return baseMapper.insert(entity) > 0;
    }

    @Override
    public boolean saveBatch(Collection<T> entityList) {
        return Db.saveBatch(entityList);
    }

    @Override
    public boolean saveOrUpdate(T entity) {
        Object id = getIdValue(entity);
        if (id == null) {
            return baseMapper.insert(entity) > 0;
        }
        return baseMapper.updateById(entity) > 0;
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<T> entityList) {
        for (T entity : entityList) {
            saveOrUpdate(entity);
        }
        return true;
    }

    @Override
    public boolean removeById(Serializable id) {
        markDeleteTime(e -> e.in("id", id));
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(Collection<? extends Serializable> idList) {
        if (idList == null || idList.isEmpty()) {
            return false;
        }
        markDeleteTime(w -> w.in("id", idList));
        return baseMapper.deleteByIds(idList) > 0;
    }

    @Override
    public boolean updateById(T entity) {
        return baseMapper.updateById(entity) > 0;
    }

    @Override
    public boolean update(T entity, Wrapper<T> updateWrapper) {
        return baseMapper.update(entity, updateWrapper) > 0;
    }

    @Override
    public T getById(Serializable id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<T> listByIds(Collection<? extends Serializable> idList) {
        return baseMapper.selectBatchIds(idList);
    }

    @Override
    public List<T> list() {
        return baseMapper.selectList(null);
    }

    @Override
    public List<T> list(Wrapper<T> queryWrapper) {
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Page<T> page(Page<T> page) {
        return baseMapper.selectPage(page, null);
    }

    @Override
    public Page<T> page(Page<T> page, Wrapper<T> queryWrapper) {
        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public long count() {
        Long c = baseMapper.selectCount(null);
        return c == null ? 0 : c;
    }

    @Override
    public long count(Wrapper<T> queryWrapper) {
        Long c = baseMapper.selectCount(queryWrapper);
        return c == null ? 0 : c;
    }

    @Override
    public boolean remove(Wrapper<T> queryWrapper) {
        return baseMapper.delete(queryWrapper) > 0;
    }

    @Override
    public T getOne(Wrapper<T> queryWrapper) {
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public BaseMapper<T> getMapper() {
        return baseMapper;
    }

    /**
     * 删除前回填 delete_time（仅影响带 delete_time 列的实体，规范保留 aries 语义）
     *
     * @param where 删除条件构造器
     */
    private void markDeleteTime(java.util.function.Consumer<com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<T>> where) {
        try {
            T marker = entityClass.getDeclaredConstructor().newInstance();
            java.beans.PropertyDescriptor pd = new java.beans.PropertyDescriptor("deleteTime", entityClass);
            pd.getWriteMethod().invoke(marker, LocalDateTime.now());
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<T> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            where.accept(wrapper);
            baseMapper.update(marker, wrapper);
        } catch (Exception e) {
            // 无 delete_time 字段或反射异常时跳过回填，不影响删除主流程
            log.debug("delete_time 回填跳过: {}", e.getMessage());
        }
    }

    private Object getIdValue(T entity) {
        try {
            return new java.beans.PropertyDescriptor("id", entityClass).getReadMethod().invoke(entity);
        } catch (Exception e) {
            return null;
        }
    }
}
