package com.aries.admin.module.system.service;

import com.aries.admin.common.context.UserContext;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.module.system.entity.SysSerialNumber;
import com.aries.admin.module.system.entity.SysSerialNumberRecord;
import com.aries.admin.module.system.mapper.SysSerialNumberMapper;
import com.aries.admin.module.system.entity.SysUser;
import com.aries.admin.module.system.mapper.SysSerialNumberRecordMapper;
import com.aries.admin.module.system.service.ISysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 单号生成服务（借鉴 SmartAdmin serialnumber）：事务 + 行锁领号，并发安全不重号。
 *
 * @author aries
 */
@Service
@RequiredArgsConstructor
public class SysSerialNumberService {

    private final SysSerialNumberMapper serialNumberMapper;
    private final SysSerialNumberRecordMapper serialNumberRecordMapper;
    private final ISysUserService sysUserService;

    /** 生成下一个单号（供业务方调用）；规则开启留痕时，取号记录与序号回写同事务落库 */
    @Transactional(rollbackFor = Exception.class)
    public String next(String businessName) {
        SysSerialNumber rule = serialNumberMapper.selectByBusinessNameForUpdate(businessName);
        if (rule == null) {
            throw new BusinessException("单号规则不存在: " + businessName);
        }
        long nextNumber = calculateNext(rule);
        serialNumberMapper.updateLastNumber(rule.getId(), nextNumber, LocalDateTime.now());
        String serialNumber = render(rule.getFormat(), nextNumber);

        // 取号留痕（按规则开关）：与领号同事务，序号回滚则留痕一并回滚。
        // 取号人记录"用户名快照"（用户 id + 当时用户名），服务/异步调用无登录态时两者为空
        if (Integer.valueOf(1).equals(rule.getTraceFlag())) {
            Long userId = UserContext.getCurrentUserId();
            SysSerialNumberRecord record = new SysSerialNumberRecord();
            record.setBusinessName(businessName);
            record.setSerialNumber(serialNumber);
            record.setUserId(userId);
            record.setUserName(userId != null ? resolveUsername(userId) : null);
            serialNumberRecordMapper.insert(record);
        }
        return serialNumber;
    }

    /** 查用户名快照（主键查，失败不阻断留痕） */
    private String resolveUsername(Long userId) {
        try {
            SysUser user = sysUserService.getById(userId);
            return user != null ? user.getUsername() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** 试生成（不落库，不消耗序号、不留痕） */
    public String preview(Long id) {
        SysSerialNumber rule = serialNumberMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException("单号规则不存在");
        }
        long nextNumber = calculateNext(rule);
        return render(rule.getFormat(), nextNumber);
    }

    /** 留痕记录分页（按业务名称倒序） */
    public Page<SysSerialNumberRecord> listRecords(String businessName, Integer current, Integer size) {
        return serialNumberRecordMapper.selectPage(
                Page.of(current, size),
                new LambdaQueryWrapper<SysSerialNumberRecord>()
                        .eq(SysSerialNumberRecord::getBusinessName, businessName)
                        .orderByDesc(SysSerialNumberRecord::getId));
    }

    /** 计算下一个数字：按周期规则判断是否重置，步长 1 + 随机增量 */
    private long calculateNext(SysSerialNumber rule) {
        boolean reset;
        LocalDate today = LocalDate.now();
        LocalDateTime lastTime = rule.getLastTime();
        if (lastTime == null || rule.getLastNumber() == null) {
            reset = true;
        } else {
            LocalDate lastDate = lastTime.toLocalDate();
            reset = switch (rule.getRuleType()) {
                case "year" -> lastDate.getYear() != today.getYear();
                case "month" -> lastDate.getYear() != today.getYear()
                        || lastDate.getMonthValue() != today.getMonthValue();
                case "day" -> !lastDate.isEqual(today);
                default -> false;
            };
        }

        long base = reset ? rule.getInitNumber() : rule.getLastNumber();
        int randomRange = rule.getStepRandomRange() == null ? 0 : rule.getStepRandomRange();
        long step = 1 + (randomRange > 0 ? ThreadLocalRandom.current().nextInt(randomRange) : 0);
        return base + step;
    }

    /** 按 format 渲染单号：[yyyy][mm][dd] 日期，[n+] 数字（位数=占位符长度） */
    private String render(String format, long number) {
        LocalDate today = LocalDate.now();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < format.length()) {
            if (format.charAt(i) == '[') {
                int close = format.indexOf(']', i);
                if (close < 0) {
                    sb.append(format.charAt(i++));
                    continue;
                }
                String token = format.substring(i + 1, close);
                switch (token) {
                    case "yyyy" -> sb.append(today.getYear());
                    case "mm" -> sb.append(String.format("%02d", today.getMonthValue()));
                    case "dd" -> sb.append(String.format("%02d", today.getDayOfMonth()));
                    default -> {
                        if (token.matches("n+")) {
                            sb.append(String.format("%0" + token.length() + "d", number));
                        } else {
                            sb.append('[').append(token).append(']');
                        }
                    }
                }
                i = close + 1;
            } else {
                sb.append(format.charAt(i++));
            }
        }
        return sb.toString();
    }

    public Page<SysSerialNumber> pageList(Integer current, Integer size, String businessName) {
        return serialNumberMapper.selectPage(
                Page.of(current, size),
                new LambdaQueryWrapper<SysSerialNumber>()
                        .like(businessName != null && !businessName.isBlank(), SysSerialNumber::getBusinessName, businessName)
                        .orderByAsc(SysSerialNumber::getId));
    }
}
