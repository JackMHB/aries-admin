package com.aries.admin.common.heartbeat;

import com.aries.admin.module.system.entity.SysHeartbeatRecord;
import com.aries.admin.module.system.mapper.SysHeartbeatRecordMapper;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

/**
 * 应用心跳管理器（借鉴 SmartAdmin HeartbeatManager）：独立 daemon 线程周期上报运行记录，
 * 不占用 Quartz 白名单任务（防止被误删导致心跳断流），同时清理 30 天前历史记录。
 *
 * @author aries
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HeartbeatManager {

    /** 心跳上报间隔（秒） */
    private static final long INTERVAL_SECONDS = 60;
    /** 历史记录保留天数 */
    private static final int RETAIN_DAYS = 30;

    private final SysHeartbeatRecordMapper heartbeatRecordMapper;

    @Value("${spring.application.name:aries-admin}")
    private String applicationName;

    private ScheduledExecutorService scheduler;

    @PostConstruct
    public void start() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "aries-heartbeat");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::beat, 0, INTERVAL_SECONDS, TimeUnit.SECONDS);
        log.info("心跳管理器已启动，上报间隔 {}s", INTERVAL_SECONDS);
    }

    void beat() {
        try {
            LocalDateTime now = LocalDateTime.now();
            SysHeartbeatRecord record = new SysHeartbeatRecord();
            record.setProjectPath(applicationName);
            record.setServerIp(localIp());
            record.setProcessNo(processNo());
            record.setProcessStartTime(processStartTime());
            record.setHeartBeatTime(now);
            heartbeatRecordMapper.insert(record);

            heartbeatRecordMapper.deleteExpire(now.minusDays(RETAIN_DAYS));
        } catch (Exception e) {
            log.warn("心跳上报失败: {}", e.getMessage());
        }
    }

    private String localIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "127.0.0.1";
        }
    }

    private Integer processNo() {
        return (int) ProcessHandle.current().pid();
    }

    private LocalDateTime processStartTime() {
        return LocalDateTime.now()
                .minus(ManagementFactory.getRuntimeMXBean().getUptime(), java.time.temporal.ChronoUnit.MILLIS);
    }

    @PreDestroy
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
