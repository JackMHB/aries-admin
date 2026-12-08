package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.aries.admin.module.system.dto.ApiLogStatsVO;
import com.aries.admin.module.system.entity.SysApiLog;
import com.aries.admin.module.system.mapper.SysApiLogMapper;
import com.aries.admin.module.system.service.ISysApiLogService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * 接口日志 Service 实现
 */
@Service
@RequiredArgsConstructor
public class SysApiLogServiceImpl extends BaseServiceImpl<SysApiLog> implements ISysApiLogService {

    
    private final SysApiLogMapper sysApiLogMapper;

    @Override
    public Page<SysApiLog> selectApiLogPage(Page<SysApiLog> page, SysApiLog apiLog) {
        QueryWrapper query = new QueryWrapper<>();

        if (StringUtils.hasText(apiLog.getOperName())) {
            query.like("oper_name", apiLog.getOperName());
        }
        if (StringUtils.hasText(apiLog.getRequestUrl())) {
            query.like("request_url", apiLog.getRequestUrl());
        }
        if (StringUtils.hasText(apiLog.getRequestMethod())) {
            query.eq("request_method", apiLog.getRequestMethod());
        }
        if (apiLog.getStatus() != null) {
            query.eq("status", apiLog.getStatus());
        }
        if (StringUtils.hasText(apiLog.getOperIp())) {
            query.like("oper_ip", apiLog.getOperIp());
        }

        query.orderByDesc("create_time");
        return this.page(page, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertApiLog(SysApiLog apiLog) {
        return this.save(apiLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cleanApiLog() {
        return sysApiLogMapper.cleanApiLog() >= 0;
    }

    @Override
    public List<SysApiLog> exportApiLog(SysApiLog apiLog) {
        QueryWrapper query = new QueryWrapper<>();

        if (StringUtils.hasText(apiLog.getOperName())) {
            query.like("oper_name", apiLog.getOperName());
        }
        if (StringUtils.hasText(apiLog.getRequestUrl())) {
            query.like("request_url", apiLog.getRequestUrl());
        }
        if (apiLog.getStatus() != null) {
            query.eq("status", apiLog.getStatus());
        }

        query.orderByDesc("create_time");
        return this.list(query);
    }

    @Override
    public ApiLogStatsVO getStats(int hours) {
        int safeHours = hours <= 0 ? 24 : Math.min(hours, 168);
        ApiLogStatsVO vo = new ApiLogStatsVO();

        Map<String, Object> overview = sysApiLogMapper.selectOverview(safeHours);
        if (overview != null) {
            vo.setTotal(toLong(overview.get("total")));
            vo.setSuccessCount(toLong(overview.get("successCount")));
            vo.setErrorCount(toLong(overview.get("errorCount")));
            vo.setAvgCostTime(toDouble(overview.get("avgCostTime")));
        }

        vo.setMethodStats(toNameValues(sysApiLogMapper.selectMethodStats(safeHours)));
        vo.setStatusStats(toNameValues(sysApiLogMapper.selectStatusStats(safeHours)));
        vo.setTopUrls(toNameValues(sysApiLogMapper.selectTopUrls(safeHours, 8)));

        List<ApiLogStatsVO.TrendPoint> trend = new ArrayList<>();
        List<Map<String, Object>> trendRows = sysApiLogMapper.selectHourlyTrend(safeHours);
        if (trendRows != null) {
            for (Map<String, Object> row : trendRows) {
                trend.add(new ApiLogStatsVO.TrendPoint(
                        String.valueOf(row.get("timeLabel")),
                        toLong(row.get("total")),
                        toLong(row.get("errorCount")),
                        toDouble(row.get("avgCost"))
                ));
            }
        }
        vo.setTrend(trend);
        return vo;
    }

    private List<ApiLogStatsVO.NameValue> toNameValues(List<Map<String, Object>> rows) {
        List<ApiLogStatsVO.NameValue> list = new ArrayList<>();
        if (rows == null) {
            return list;
        }
        for (Map<String, Object> row : rows) {
            Object name = row.get("name");
            list.add(new ApiLogStatsVO.NameValue(
                    name == null ? "未知" : String.valueOf(name),
                    toLong(row.get("value"))
            ));
        }
        return list;
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return 0L;
        }
    }

    private double toDouble(Object value) {
        if (value == null) {
            return 0D;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0D;
        }
    }
}
