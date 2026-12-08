package com.aries.admin.module.system.mapper;

import com.aries.admin.framework.base.mapper.BasePlusMapper;
import com.aries.admin.module.system.entity.SysHeartbeatRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 应用心跳记录 Mapper：心跳历史为日志性质数据，清理走物理删除。
 *
 * @author aries
 */
@Mapper
public interface SysHeartbeatRecordMapper extends BasePlusMapper<SysHeartbeatRecord> {

    /** 物理删除指定时间之前的心跳记录（保留窗口外数据无审计价值） */
    @Delete("DELETE FROM sys_heartbeat_record WHERE heart_beat_time < #{expireTime}")
    int deleteExpire(@Param("expireTime") LocalDateTime expireTime);
}
