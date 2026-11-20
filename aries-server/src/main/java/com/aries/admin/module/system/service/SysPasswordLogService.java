package com.aries.admin.module.system.service;

import cn.hutool.crypto.digest.BCrypt;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.module.system.entity.SysPasswordLog;
import com.aries.admin.module.system.mapper.SysPasswordLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 密码历史服务（借鉴 SmartAdmin SecurityPasswordService）：
 * 记录每次改密的新旧 BCrypt 哈希，"近 N 次不可重复"通过 BCrypt.matches 逐条验证（哈希自带盐可直接比对）。
 *
 * @author aries
 */
@Service
@RequiredArgsConstructor
public class SysPasswordLogService {

    private final SysPasswordLogMapper passwordLogMapper;
    private final ISysSettingService settingService;

    /**
     * 校验新密码是否与最近 N 次历史重复（N 来自 sys.password.notAllowRepeatTimes，<1 放行）
     *
     * @throws BusinessException 新密码与历史重复时
     */
    public void validateNotRepeat(Long userId, String newPassword) {
        int limit = settingService.getNotAllowRepeatTimes();
        if (limit < 1) {
            return;
        }
        List<SysPasswordLog> logs = passwordLogMapper.selectList(
                new LambdaQueryWrapper<SysPasswordLog>()
                        .eq(SysPasswordLog::getUserId, userId)
                        .orderByDesc(SysPasswordLog::getId)
                        .last("LIMIT " + limit));
        for (SysPasswordLog log : logs) {
            String hash = log.getNewHash();
            if (hash != null && BCrypt.checkpw(newPassword, hash)) {
                throw new BusinessException("新密码与最近 " + limit + " 次使用过的密码重复，请更换");
            }
        }
    }

    /**
     * 记录一次改密（哈希落库，不存明文）
     */
    public void saveLog(Long userId, String oldHash, String newHash) {
        SysPasswordLog log = new SysPasswordLog();
        log.setUserId(userId);
        log.setOldHash(oldHash);
        log.setNewHash(newHash);
        log.setCreateTime(LocalDateTime.now());
        log.setUpdateTime(LocalDateTime.now());
        log.setIsDeleted(0);
        passwordLogMapper.insert(log);
    }
}
