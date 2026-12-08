package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysPost;
import com.aries.admin.module.system.mapper.SysPostMapper;
import com.aries.admin.module.system.mapper.SysUserPostMapper;
import com.aries.admin.module.system.service.ISysPostService;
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
 * 系统岗位Service实现类
 * 继承 CacheableServiceImpl 获得更多便捷方法和缓存功能
 *
 * @author Aries
 */
@Service
@CacheConfig(cacheNames = "post")
@RequiredArgsConstructor
public class SysPostServiceImpl extends BaseServiceImpl<SysPost> implements ISysPostService {

    
    private final SysPostMapper sysPostMapper;

    
    private final SysUserPostMapper sysUserPostMapper;

    @Override
    @Cacheable(key = "'code:' + #postCode")
    public SysPost selectByPostCode(String postCode) {
        return sysPostMapper.selectByPostCode(postCode);
    }

    @Override
    @Cacheable(key = "'name:' + #postName")
    public SysPost selectByPostName(String postName) {
        return sysPostMapper.selectByPostName(postName);
    }

    @Override
    public Page<SysPost> selectPostPage(Page<SysPost> page, SysPost post) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(post.getPostName())) {
            query.like("post_name", post.getPostName());
        }
        if (StringUtils.hasText(post.getPostCode())) {
            query.like("post_code", post.getPostCode());
        }
        if (post.getStatus() != null) {
            query.eq("status", post.getStatus());
        }

        query.orderByAsc("post_sort");
        query.orderByDesc("create_time");

        return this.page(page, query);
    }

    @Override
    @Cacheable(key = "'user:' + #userId")
    public List<SysPost> selectPostsByUserId(Long userId) {
        return sysPostMapper.selectPostsByUserId(userId);
    }

    @Override
    @Cacheable(key = "'normal'")
    public List<SysPost> selectNormalPosts() {
        return sysPostMapper.selectNormalPosts();
    }

    @Override
    @Cacheable(key = "#id")
    public SysPost getPostById(Long id) {
        return super.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean insertPost(SysPost post) {
        return this.save(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
        @CacheEvict(key = "'code:' + #post.postCode", condition = "#post.postCode != null"),
        @CacheEvict(key = "'name:' + #post.postName", condition = "#post.postName != null"),
        @CacheEvict(key = "#post.id", condition = "#post.id != null")
    })
    public boolean updatePost(SysPost post) {
        return this.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deletePostById(Long postId) {
        // 先删除岗位与用户的关联关系
        QueryWrapper queryUserPost = new QueryWrapper<>()
                .eq("post_id", postId);
        sysUserPostMapper.delete(queryUserPost);

        // 再删除岗位
        return this.removeById(postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(allEntries = true)
    public boolean deletePosts(Long[] postIds) {
        if (postIds == null || postIds.length == 0) {
            return false;
        }

        // 依次删除每个岗位及其关联数据
        for (Long postId : postIds) {
            deletePostById(postId);
        }

        return true;
    }

    @Override
    public boolean checkPostCodeUnique(String postCode, Long postId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("post_code", postCode)
                .eq("is_deleted", 0);

        if (postId != null) {
            query.ne("id", postId);
        }

        return this.count(query) == 0;
    }

    @Override
    public boolean checkPostNameUnique(String postName, Long postId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("post_name", postName)
                .eq("is_deleted", 0);

        if (postId != null) {
            query.ne("id", postId);
        }

        return this.count(query) == 0;
    }

    @Override
    public List<SysPost> exportPost(SysPost post) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(post.getPostName())) {
            query.like("post_name", post.getPostName());
        }
        if (post.getStatus() != null) {
            query.eq("status", post.getStatus());
        }

        return this.list(query);
    }
}
