package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysConfig;
import com.aries.admin.module.system.mapper.SysConfigMapper;
import com.aries.admin.module.system.service.ISysConfigService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import lombok.extern.slf4j.Slf4j;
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
 * 系统配置Service实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries
 */
@Slf4j
@Service
@CacheConfig(cacheNames = "sysConfig")
@RequiredArgsConstructor
public class SysConfigServiceImpl extends BaseServiceImpl<SysConfig> implements ISysConfigService {

    
    private final SysConfigMapper sysConfigMapper;

    @Override
    @Cacheable(key = "'key:' + #configKey")
    public SysConfig selectByConfigKey(String configKey) {
        return sysConfigMapper.selectByConfigKey(configKey);
    }

    @Override
    public Page<SysConfig> selectConfigPage(Page<SysConfig> page, SysConfig config) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(config.getConfigName())) {
            query.like("config_name", config.getConfigName());
        }
        if (StringUtils.hasText(config.getConfigKey())) {
            query.like("config_key", config.getConfigKey());
        }
        if (StringUtils.hasText(config.getConfigType())) {
            query.eq("config_type", config.getConfigType());
        }

        query.orderByDesc("create_time");

        return this.page(page, query);
    }

    @Override
    @Cacheable(key = "'all'")
    public List<SysConfig> selectAllConfigs() {
        return sysConfigMapper.selectAllConfigs();
    }

    @Override
    @Cacheable(key = "'type:' + #configType")
    public List<SysConfig> selectByConfigType(String configType) {
        return sysConfigMapper.selectByConfigType(configType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean insertConfig(SysConfig config) {
        return this.save(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
        @CacheEvict(key = "'key:' + #config.configKey", condition = "#config.configKey != null"),
        @CacheEvict(key = "'type:' + #config.configType", condition = "#config.configType != null"),
        @CacheEvict(key = "#config.id", condition = "#config.id != null"),
        @CacheEvict(key = "'all'")
    })
    public boolean updateConfig(SysConfig config) {
        return this.updateById(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deleteConfigs(Long[] configIds) {
        return this.removeByIds(Arrays.asList(configIds));
    }

    @Override
    public boolean checkConfigKeyUnique(String configKey, Long configId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("config_key", configKey)
                .eq("is_deleted", 0);

        if (configId != null) {
            query.ne("id", configId);
        }

        return this.count(query) == 0;
    }

    @Override
    @Cacheable(key = "'value:' + #configKey")
    public String getConfigValueByKey(String configKey) {
        SysConfig config = selectByConfigKey(configKey);
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
        @CacheEvict(key = "'key:' + #configKey"),
        @CacheEvict(key = "'value:' + #configKey"),
        @CacheEvict(key = "'all'")
    })
    public boolean updateConfigValueByKey(String configKey, String configValue) {
        SysConfig config = selectByConfigKey(configKey);
        if (config != null) {
            config.setConfigValue(configValue);
            return updateConfig(config);
        }
        return false;
    }

    @Override
    @CacheEvict(allEntries = true)
    public void refreshCache() {
        log.info("清空系统配置缓存");
        // @CacheEvict注解会自动清除sysConfig缓存空间的所有数据
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean removeBatchByIds(List<Long> ids) {
        if(ids == null || ids.isEmpty()){
            return false;
        }
        return this.removeByIds(ids);
    }
}
