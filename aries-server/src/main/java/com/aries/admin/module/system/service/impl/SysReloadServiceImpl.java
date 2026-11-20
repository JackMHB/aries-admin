package com.aries.admin.module.system.service.impl;

import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.common.reload.SmartReloadManager;
import com.aries.admin.module.system.entity.SysReloadItem;
import com.aries.admin.module.system.mapper.SysReloadItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配置热更新服务：页面展示热更新项与注册状态，触发即时执行。
 *
 * @author aries
 */
@Service
@RequiredArgsConstructor
public class SysReloadServiceImpl {

    private final SysReloadItemMapper reloadItemMapper;
    private final SmartReloadManager reloadManager;

    public Page<SysReloadItem> pageList(Integer current, Integer size) {
        Page<SysReloadItem> page = reloadItemMapper.selectPage(
                Page.of(current, size),
                new LambdaQueryWrapper<SysReloadItem>().orderByAsc(SysReloadItem::getId));
        page.getRecords().forEach(item ->
                item.setRegistered(reloadManager.contains(item.getTag())));
        return page;
    }

    /** 触发指定热更新项，更新触发标识与执行结果 */
    public String executions(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new BusinessException("缺少热更新项标识（tag）");
        }
        SmartReloadManager.ReloadResult outcome = reloadManager.execute(tag, null);
        SysReloadItem item = reloadItemMapper.selectOne(
                new LambdaQueryWrapper<SysReloadItem>().eq(SysReloadItem::getTag, tag));
        if (item == null) {
            throw new BusinessException(outcome.ok() ? "热更新执行成功，但热更新项记录缺失" : outcome.message());
        }
        item.setIdentification(SmartReloadManager.nextIdentification());
        item.setLastResult((outcome.ok() ? "[成功] " : "[失败] ") + outcome.message() + " @" + LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());
        reloadItemMapper.updateById(item);
        if (!outcome.ok()) {
            throw new BusinessException(outcome.message());
        }
        return outcome.message();
    }

    /** 全部已注册 tag（供下拉/校验） */
    public List<String> registeredTags() {
        return List.copyOf(reloadManager.registeredCommands().keySet());
    }
}
