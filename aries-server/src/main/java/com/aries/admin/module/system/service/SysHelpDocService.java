package com.aries.admin.module.system.service;

import com.aries.admin.common.context.UserContext;
import com.aries.admin.module.system.entity.SysHelpDoc;
import com.aries.admin.module.system.entity.SysHelpDocCatalog;
import com.aries.admin.module.system.entity.SysHelpDocViewRecord;
import com.aries.admin.module.system.mapper.SysHelpDocCatalogMapper;
import com.aries.admin.module.system.mapper.SysHelpDocMapper;
import com.aries.admin.module.system.mapper.SysHelpDocViewRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 帮助文档服务（借鉴 SmartAdmin helpdoc）：目录树 + 文档 CRUD + 浏览计数与记录。
 *
 * @author aries
 */
@Service
@RequiredArgsConstructor
public class SysHelpDocService {

    private final SysHelpDocCatalogMapper catalogMapper;
    private final SysHelpDocMapper docMapper;
    private final SysHelpDocViewRecordMapper viewRecordMapper;

    // ==================== 目录 ====================

    /** 目录树 */
    public List<SysHelpDocCatalog> catalogTree() {
        List<SysHelpDocCatalog> all = catalogMapper.selectList(
                new LambdaQueryWrapper<SysHelpDocCatalog>().orderByAsc(SysHelpDocCatalog::getSort));
        return buildTree(all, 0L);
    }

    private List<SysHelpDocCatalog> buildTree(List<SysHelpDocCatalog> all, Long parentId) {
        Map<Long, List<SysHelpDocCatalog>> byParent = all.stream()
                .collect(Collectors.groupingBy(SysHelpDocCatalog::getParentId));
        return buildChildren(byParent, parentId);
    }

    private List<SysHelpDocCatalog> buildChildren(Map<Long, List<SysHelpDocCatalog>> byParent, Long parentId) {
        List<SysHelpDocCatalog> children = byParent.getOrDefault(parentId, new ArrayList<>());
        children.sort(Comparator.comparing(SysHelpDocCatalog::getSort));
        children.forEach(c -> c.setChildren(buildChildren(byParent, c.getId())));
        return children;
    }

    public void saveCatalog(SysHelpDocCatalog catalog) {
        if (catalog.getId() == null) {
            catalogMapper.insert(catalog);
        } else {
            catalogMapper.updateById(catalog);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCatalog(Long id) {
        long childCount = catalogMapper.selectCount(
                new LambdaQueryWrapper<SysHelpDocCatalog>().eq(SysHelpDocCatalog::getParentId, id));
        if (childCount > 0) {
            throw new IllegalArgumentException("存在子目录，无法删除");
        }
        long docCount = docMapper.selectCount(
                new LambdaQueryWrapper<SysHelpDoc>().eq(SysHelpDoc::getCatalogId, id));
        if (docCount > 0) {
            throw new IllegalArgumentException("目录下存在文档，无法删除");
        }
        catalogMapper.deleteById(id);
    }

    // ==================== 文档 ====================

    public List<SysHelpDoc> listByCatalog(Long catalogId) {
        return docMapper.selectList(new LambdaQueryWrapper<SysHelpDoc>()
                .eq(catalogId != null, SysHelpDoc::getCatalogId, catalogId)
                .orderByAsc(SysHelpDoc::getSort).orderByAsc(SysHelpDoc::getId));
    }

    public void saveDoc(SysHelpDoc doc) {
        if (doc.getId() == null) {
            doc.setPageViewCount(0);
            doc.setUserViewCount(0);
            docMapper.insert(doc);
        } else {
            docMapper.updateById(doc);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDoc(Long id) {
        docMapper.deleteById(id);
        viewRecordMapper.delete(new LambdaQueryWrapper<SysHelpDocViewRecord>().eq(SysHelpDocViewRecord::getDocId, id));
    }

    // ==================== 浏览 ====================

    /** 浏览文档：PV+1，一用户一行的 UV 记录 */
    @Transactional(rollbackFor = Exception.class)
    public SysHelpDoc view(Long docId) {
        SysHelpDoc doc = docMapper.selectById(docId);
        if (doc == null) {
            return null;
        }
        doc.setPageViewCount(doc.getPageViewCount() + 1);
        docMapper.updateById(doc);

        Long userId = UserContext.getCurrentUserId();
        SysHelpDocViewRecord record = viewRecordMapper.selectOne(
                new LambdaQueryWrapper<SysHelpDocViewRecord>()
                        .eq(SysHelpDocViewRecord::getDocId, docId)
                        .eq(SysHelpDocViewRecord::getUserId, userId));
        if (record == null) {
            record = new SysHelpDocViewRecord();
            record.setDocId(docId);
            record.setUserId(userId);
            record.setViewCount(1);
            record.setFirstTime(LocalDateTime.now());
            record.setLastTime(LocalDateTime.now());
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            record.setIsDeleted(0);
            viewRecordMapper.insert(record);
            doc.setUserViewCount(doc.getUserViewCount() + 1);
            docMapper.updateById(doc);
        } else {
            record.setViewCount(record.getViewCount() + 1);
            record.setLastTime(LocalDateTime.now());
            viewRecordMapper.updateById(record);
        }
        return doc;
    }
}
