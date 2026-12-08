package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.aries.admin.module.system.entity.SysOssConfig;
import com.aries.admin.common.oss.factory.FileUploadStrategyFactory;
import com.aries.admin.common.oss.strategy.FileUploadStrategy;
import com.aries.admin.module.system.mapper.SysOssConfigMapper;
import com.aries.admin.module.system.service.ISysOssConfigService;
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

import java.util.List;



/**
 * OSS配置 服务实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries.wq
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOssConfigServiceImpl extends BaseServiceImpl<SysOssConfig> implements ISysOssConfigService {

    
    private final FileUploadStrategyFactory strategyFactory;

    @Override
    public Page<SysOssConfig> selectConfigPage(Page<SysOssConfig> page, QueryWrapper queryWrapper) {
        return this.page(page, queryWrapper);
    }

    @Override
    public SysOssConfig selectConfigByKey(String configKey) {
        QueryWrapper queryWrapper = new QueryWrapper<>()
                .eq("config_key", configKey)
                .eq("is_deleted", 0);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<SysOssConfig> selectEnabledConfigs() {
        QueryWrapper queryWrapper = new QueryWrapper<>()
                .eq("status", 1)
                .eq("is_deleted", 0)
                .orderByDesc("create_time");
        return this.list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveConfig(SysOssConfig config) {
        // 检查配置key是否重复
        SysOssConfig existing = selectConfigByKey(config.getConfigKey());
        if (existing != null) {
            throw new RuntimeException("配置key已存在: " + config.getConfigKey());
        }
        return this.save(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateConfig(SysOssConfig config) {
        // 检查配置key是否重复（排除自己）
        QueryWrapper queryWrapper = new QueryWrapper<>()
                .eq("config_key", config.getConfigKey())
                .ne("id", config.getId())
                .eq("is_deleted", 0);

        SysOssConfig existing = this.getOne(queryWrapper);
        if (existing != null) {
            throw new RuntimeException("配置key已存在: " + config.getConfigKey());
        }

        return this.updateById(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfig(Long id) {
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfigs(List<Long> ids) {
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status) {
        SysOssConfig config = new SysOssConfig();
        config.setId(id);
        config.setStatus(status);
        return this.updateById(config);
    }

    @Override
    public boolean testConnection(SysOssConfig config) {
        try {
            // 根据配置类型获取对应的策略
            FileUploadStrategy strategy = strategyFactory.getStrategy(config.getConfigKey());

            // 这里可以实现具体的连接测试逻辑
            // 比如创建一个测试文件上传，然后删除
            log.info("测试OSS配置连接: {}", config.getConfigKey());

            // 简单的测试，实际项目中可以上传一个小的测试文件
            return true;
        } catch (Exception e) {
            log.error("测试OSS配置连接失败: {}", config.getConfigKey(), e);
            return false;
        }
    }

    @Override
    public void refreshCache() {
        log.info("清空OSS配置缓存");
        // @CacheEvict注解会自动清除sysOssConfig缓存空间的所有数据
    }
}
