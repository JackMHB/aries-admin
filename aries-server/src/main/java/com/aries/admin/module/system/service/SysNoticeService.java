package com.aries.admin.module.system.service;

import com.aries.admin.common.context.UserContext;
import com.aries.admin.common.websocket.NotificationWebSocketHandler;
import com.aries.admin.module.system.entity.SysNotice;
import com.aries.admin.module.system.entity.SysNoticeVisibleRange;
import com.aries.admin.module.system.entity.SysNoticeViewRecord;
import com.aries.admin.module.system.mapper.SysNoticeMapper;
import com.aries.admin.module.system.mapper.SysNoticeVisibleRangeMapper;
import com.aries.admin.module.system.mapper.SysNoticeViewRecordMapper;
import com.aries.admin.module.system.mapper.SysUserDeptMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 站内通知服务（借鉴 SmartAdmin notice）：可见范围过滤 + 已读记录 + WebSocket 实时推送。
 *
 * @author aries
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysNoticeService {

    private final SysNoticeMapper noticeMapper;
    private final SysNoticeVisibleRangeMapper visibleRangeMapper;
    private final SysNoticeViewRecordMapper viewRecordMapper;
    private final SysUserDeptMapper userDeptMapper;
    private final NotificationWebSocketHandler webSocketHandler;

    // ==================== 管理端 ====================

    public List<SysNotice> listAll(String title, String noticeType) {
        List<SysNotice> list = noticeMapper.selectList(new LambdaQueryWrapper<SysNotice>()
                .like(title != null && !title.isBlank(), SysNotice::getTitle, title)
                .eq(noticeType != null && !noticeType.isBlank(), SysNotice::getNoticeType, noticeType)
                .orderByDesc(SysNotice::getPublishTime).orderByDesc(SysNotice::getId));
        list.forEach(n -> n.setVisibleRanges(visibleRangeMapper.selectList(
                new LambdaQueryWrapper<SysNoticeVisibleRange>().eq(SysNoticeVisibleRange::getNoticeId, n.getId()))));
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveNotice(SysNotice notice) {
        if (notice.getId() == null) {
            notice.setPageViewCount(0);
            noticeMapper.insert(notice);
        } else {
            noticeMapper.updateById(notice);
            visibleRangeMapper.delete(new LambdaQueryWrapper<SysNoticeVisibleRange>()
                    .eq(SysNoticeVisibleRange::getNoticeId, notice.getId()));
        }
        // 重建可见范围
        if (notice.getVisibleRanges() != null && !Boolean.TRUE.equals(notice.getAllVisibleFlag())) {
            for (SysNoticeVisibleRange range : notice.getVisibleRanges()) {
                range.setId(null);
                range.setNoticeId(notice.getId());
                visibleRangeMapper.insert(range);
            }
        }
        // 已发布且全员可见 → WebSocket 广播提醒
        if (Integer.valueOf(0).equals(notice.getStatus()) && Boolean.TRUE.equals(notice.getAllVisibleFlag())
                && notice.getPublishTime() != null && !notice.getPublishTime().isAfter(LocalDateTime.now())) {
            broadcastQuietly(notice);
        }
    }

    private void broadcastQuietly(SysNotice notice) {
        try {
            webSocketHandler.broadcast(notice.getNoticeType() + "|" + notice.getTitle() + "|" + notice.getId());
        } catch (Exception e) {
            log.warn("通知 WebSocket 广播失败（不影响发布）: {}", e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteNotice(Long id) {
        noticeMapper.deleteById(id);
        visibleRangeMapper.delete(new LambdaQueryWrapper<SysNoticeVisibleRange>().eq(SysNoticeVisibleRange::getNoticeId, id));
        viewRecordMapper.delete(new LambdaQueryWrapper<SysNoticeViewRecord>().eq(SysNoticeViewRecord::getNoticeId, id));
    }

    // ==================== 用户端 ====================

    /** 当前用户可见的已发布通知（时间到点 + 全员或在范围内） */
    public List<SysNotice> listVisible() {
        Long userId = UserContext.getCurrentUserId();
        List<Long> deptIds = userDeptMapper.selectList(
                        new LambdaQueryWrapper<com.aries.admin.module.system.entity.SysUserDept>()
                                .eq(com.aries.admin.module.system.entity.SysUserDept::getUserId, userId))
                .stream().map(com.aries.admin.module.system.entity.SysUserDept::getDeptId).toList();

        List<SysNotice> published = noticeMapper.selectList(new LambdaQueryWrapper<SysNotice>()
                .eq(SysNotice::getStatus, 0)
                .le(SysNotice::getPublishTime, LocalDateTime.now())
                .orderByDesc(SysNotice::getPublishTime));
        return published.stream().filter(n -> {
            if (Boolean.TRUE.equals(n.getAllVisibleFlag())) {
                return true;
            }
            List<SysNoticeVisibleRange> ranges = visibleRangeMapper.selectList(
                    new LambdaQueryWrapper<SysNoticeVisibleRange>().eq(SysNoticeVisibleRange::getNoticeId, n.getId()));
            return ranges.stream().anyMatch(r ->
                    (r.getDataType() == 1 && r.getDataId().equals(userId))
                            || (r.getDataType() == 2 && deptIds.contains(r.getDataId())));
        }).toList();
    }

    /** 未读 = 可见通知 - 已有查看记录 */
    public List<SysNotice> listUnread() {
        Long userId = UserContext.getCurrentUserId();
        List<Long> readIds = viewRecordMapper.selectList(
                        new LambdaQueryWrapper<SysNoticeViewRecord>().eq(SysNoticeViewRecord::getUserId, userId))
                .stream().map(SysNoticeViewRecord::getNoticeId).toList();
        return listVisible().stream().filter(n -> !readIds.contains(n.getId())).toList();
    }

    /** 查看通知：计数 + 已读记录 */
    @Transactional(rollbackFor = Exception.class)
    public SysNotice view(Long noticeId) {
        SysNotice notice = noticeMapper.selectById(noticeId);
        if (notice == null) {
            return null;
        }
        notice.setPageViewCount(notice.getPageViewCount() + 1);
        noticeMapper.updateById(notice);

        Long userId = UserContext.getCurrentUserId();
        SysNoticeViewRecord record = viewRecordMapper.selectOne(
                new LambdaQueryWrapper<SysNoticeViewRecord>()
                        .eq(SysNoticeViewRecord::getNoticeId, noticeId)
                        .eq(SysNoticeViewRecord::getUserId, userId));
        LocalDateTime now = LocalDateTime.now();
        if (record == null) {
            record = new SysNoticeViewRecord();
            record.setNoticeId(noticeId);
            record.setUserId(userId);
            record.setViewCount(1);
            record.setFirstTime(now);
            record.setLastTime(now);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setIsDeleted(0);
            viewRecordMapper.insert(record);
        } else {
            record.setViewCount(record.getViewCount() + 1);
            record.setLastTime(now);
            viewRecordMapper.updateById(record);
        }
        notice.setVisibleRanges(visibleRangeMapper.selectList(
                new LambdaQueryWrapper<SysNoticeVisibleRange>().eq(SysNoticeVisibleRange::getNoticeId, noticeId)));
        return notice;
    }

    /** 全部已读：为所有可见未读通知补记录 */
    @Transactional(rollbackFor = Exception.class)
    public int markAllRead() {
        Long userId = UserContext.getCurrentUserId();
        List<Long> readIds = viewRecordMapper.selectList(
                        new LambdaQueryWrapper<SysNoticeViewRecord>().eq(SysNoticeViewRecord::getUserId, userId))
                .stream().map(SysNoticeViewRecord::getNoticeId).toList();
        LocalDateTime now = LocalDateTime.now();
        int count = 0;
        for (SysNotice n : listUnread()) {
            if (readIds.contains(n.getId())) {
                continue;
            }
            SysNoticeViewRecord record = new SysNoticeViewRecord();
            record.setNoticeId(n.getId());
            record.setUserId(userId);
            record.setViewCount(1);
            record.setFirstTime(now);
            record.setLastTime(now);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setIsDeleted(0);
            viewRecordMapper.insert(record);
            count++;
        }
        return count;
    }
}
