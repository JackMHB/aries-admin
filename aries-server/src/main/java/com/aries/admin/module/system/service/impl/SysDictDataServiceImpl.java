package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysDictData;
import com.aries.admin.module.system.mapper.SysDictDataMapper;
import com.aries.admin.module.system.service.ISysDictDataService;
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

import java.util.Arrays;
import java.util.List;



/**
 * 系统字典数据Service实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries
 */
@Service
@CacheConfig(cacheNames = "dictData")
@RequiredArgsConstructor
public class SysDictDataServiceImpl extends BaseServiceImpl<SysDictData> implements ISysDictDataService {

    
    private final SysDictDataMapper sysDictDataMapper;

    @Override
    @Cacheable(key = "'type:' + #dictType")
    public List<SysDictData> selectByDictType(String dictType) {
        return sysDictDataMapper.selectByDictType(dictType);
    }

    @Override
    @Cacheable(key = "'typeValue:' + #dictType + ':' + #dictValue")
    public SysDictData selectByDictTypeAndValue(String dictType, String dictValue) {
        return sysDictDataMapper.selectByDictTypeAndValue(dictType, dictValue);
    }

    @Override
    public Page<SysDictData> selectDictDataPage(Page<SysDictData> page, SysDictData dictData) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(dictData.getDictLabel())) {
            query.like("dict_label", dictData.getDictLabel());
        }
        if (StringUtils.hasText(dictData.getDictValue())) {
            query.like("dict_value", dictData.getDictValue());
        }
        if (StringUtils.hasText(dictData.getDictType())) {
            query.eq("dict_type", dictData.getDictType());
        }
        if (dictData.getStatus() != null) {
            query.eq("status", dictData.getStatus());
        }

        query.orderByAsc("dict_sort");
        query.orderByDesc("create_time");

        return this.page(page, query);
    }

    @Override
    @Cacheable(key = "'normal'")
    public List<SysDictData> selectNormalDictData() {
        return sysDictDataMapper.selectNormalDictData();
    }

    @Override
    @Cacheable(key = "'normalType:' + #dictType")
    public List<SysDictData> selectNormalDictDataByType(String dictType) {
        return sysDictDataMapper.selectNormalDictDataByType(dictType);
    }

    @Override
    @Cacheable(key = "#id")
    public SysDictData getDictDataById(Long id) {
        return super.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean insertDictData(SysDictData dictData) {
        return this.save(dictData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
        @CacheEvict(key = "'type:' + #dictData.dictType", condition = "#dictData.dictType != null"),
        @CacheEvict(key = "'normalType:' + #dictData.dictType", condition = "#dictData.dictType != null"),
        @CacheEvict(key = "'typeValue:' + #dictData.dictType + ':' + #dictData.dictValue",
                   condition = "#dictData.dictType != null and #dictData.dictValue != null"),
        @CacheEvict(key = "#dictData.id", condition = "#dictData.id != null"),
        @CacheEvict(key = "'normal'")
    })
    public boolean updateDictData(SysDictData dictData) {
        return this.updateById(dictData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deleteDictData(Long[] dictDataIds) {
        return this.removeByIds(Arrays.asList(dictDataIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deleteDictDataByType(String dictType) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("dict_type", dictType);
        return this.remove(query);
    }

    @Override
    public boolean checkDictValueUnique(String dictType, String dictValue, Long dictDataId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("dict_type", dictType)
                .eq("dict_value", dictValue)
                .eq("is_deleted", 0);

        if (dictDataId != null) {
            query.ne("id", dictDataId);
        }

        return this.count(query) == 0;
    }

    @Override
    @CacheEvict(allEntries = true)
    public void refreshCache() {
        // 清除所有字典数据缓存
        // @CacheEvict注解会自动清除dictData缓存空间的所有数据
    }
}
