package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysDictType;
import com.aries.admin.module.system.mapper.SysDictTypeMapper;
import com.aries.admin.module.system.service.ISysDictDataService;
import com.aries.admin.module.system.service.ISysDictTypeService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;



/**
 * 系统字典类型Service实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries
 */
@Service
@CacheConfig(cacheNames = "dictType")
@RequiredArgsConstructor
public class SysDictTypeServiceImpl extends BaseServiceImpl<SysDictType> implements ISysDictTypeService {

    
    private final SysDictTypeMapper sysDictTypeMapper;

    
    private final ISysDictDataService sysDictDataService;

    @Override
    @Cacheable(key = "'type:' + #dictType")
    public SysDictType selectByDictType(String dictType) {
        return sysDictTypeMapper.selectByDictType(dictType);
    }

    @Override
    @Cacheable(key = "'name:' + #dictName")
    public SysDictType selectByDictName(String dictName) {
        return sysDictTypeMapper.selectByDictName(dictName);
    }

    @Override
    public Page<SysDictType> selectDictTypePage(Page<SysDictType> page, SysDictType dictType) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(dictType.getDictName())) {
            query.like("dict_name", dictType.getDictName());
        }
        if (StringUtils.hasText(dictType.getDictType())) {
            query.like("dict_type", dictType.getDictType());
        }
        if (dictType.getStatus() != null) {
            query.eq("status", dictType.getStatus());
        }

        query.orderByDesc("create_time");

        return this.page(page, query);
    }

    @Override
    @Cacheable(key = "'detail:' + #dictTypeId")
    public SysDictType selectDictTypeDetailById(Long dictTypeId) {
        return sysDictTypeMapper.selectDictTypeDetailById(dictTypeId);
    }

    @Override
    @Cacheable(key = "'normal'")
    public List<SysDictType> selectNormalDictTypes() {
        return sysDictTypeMapper.selectNormalDictTypes();
    }

    @Override
    @Cacheable(key = "#id")
    public SysDictType getDictTypeById(Long id) {
        return super.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean insertDictType(SysDictType dictType) {
        return this.save(dictType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
        @CacheEvict(key = "'type:' + #dictType.dictType", condition = "#dictType.dictType != null"),
        @CacheEvict(key = "'name:' + #dictType.dictName", condition = "#dictType.dictName != null"),
        @CacheEvict(key = "'detail:' + #dictType.id", condition = "#dictType.id != null"),
        @CacheEvict(key = "#dictType.id", condition = "#dictType.id != null"),
        @CacheEvict(key = "'normal'")
    })
    public boolean updateDictType(SysDictType dictType) {
        return this.updateById(dictType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deleteDictTypeById(Long dictTypeId) {
        // 查询字典类型信息
        SysDictType dictType = this.getById(dictTypeId);
        if (dictType == null) {
            return false;
        }

        // 删除关联的字典数据
        sysDictDataService.deleteDictDataByType(dictType.getDictType());

        // 删除字典类型
        return this.removeById(dictTypeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deleteDictTypes(Long[] dictTypeIds) {
        if (dictTypeIds == null || dictTypeIds.length == 0) {
            return false;
        }

        // 依次删除每个字典类型及其关联的字典数据
        for (Long dictTypeId : dictTypeIds) {
            deleteDictTypeById(dictTypeId);
        }

        return true;
    }

    @Override
    public boolean checkDictTypeUnique(String dictType, Long dictTypeId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("dict_type", dictType)
                .eq("is_deleted", 0);

        if (dictTypeId != null) {
            query.ne("id", dictTypeId);
        }

        return this.count(query) == 0;
    }

    @Override
    public boolean checkDictNameUnique(String dictName, Long dictTypeId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("dict_name", dictName)
                .eq("is_deleted", 0);

        if (dictTypeId != null) {
            query.ne("id", dictTypeId);
        }

        return this.count(query) == 0;
    }

    @Override
    @CacheEvict(allEntries = true)
    public void refreshCache() {
        // 清除所有字典类型缓存
        // @CacheEvict注解会自动清除dictType缓存空间的所有数据
    }
}
