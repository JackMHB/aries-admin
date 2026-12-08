package com.aries.admin.module.system.mapper;

import com.aries.admin.framework.base.mapper.BasePlusMapper;
import com.aries.admin.module.system.entity.SysApiLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 接口日志 Mapper
 */
@Mapper
public interface SysApiLogMapper extends BasePlusMapper<SysApiLog> {

    int cleanApiLog();

    Map<String, Object> selectOverview(@Param("hours") int hours);

    List<Map<String, Object>> selectMethodStats(@Param("hours") int hours);

    List<Map<String, Object>> selectStatusStats(@Param("hours") int hours);

    List<Map<String, Object>> selectHourlyTrend(@Param("hours") int hours);

    List<Map<String, Object>> selectTopUrls(@Param("hours") int hours, @Param("limit") int limit);
}
