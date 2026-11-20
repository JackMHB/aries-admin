package com.aries.admin.common.reload;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 配置热更新管理器：内存注册表（tag → 命令），供热更新管理页触发执行。
 * 单机部署直接同步执行；将来集群扩展时可将触发标识落库由各节点拉取（sys_reload_item.identification）。
 *
 * @author aries
 */
@Slf4j
@Component
public class SmartReloadManager {

    private final Map<String, SmartReloadCommand> commands = new ConcurrentHashMap<>();

    /** 组件启动时注册命令，重复 tag 以最后注册者为准 */
    public void register(SmartReloadCommand command) {
        commands.put(command.tag(), command);
        log.info("热更新命令已注册: {}", command.tag());
    }

    /** 是否存在已注册命令 */
    public boolean contains(String tag) {
        return commands.containsKey(tag);
    }

    /** 已注册命令的只读视图 */
    public Map<String, SmartReloadCommand> registeredCommands() {
        return Collections.unmodifiableMap(commands);
    }

    /**
     * 重载执行结果
     */
    public record ReloadResult(boolean ok, String message) {
    }

    /**
     * 执行指定 tag 的重载
     */
    public synchronized ReloadResult execute(String tag, String args) {
        SmartReloadCommand command = commands.get(tag);
        if (command == null) {
            return new ReloadResult(false, "未找到该热更新项的处理命令（组件未注册或已下线）");
        }
        try {
            String result = command.reload(args);
            log.info("热更新项 [{}] 执行成功: {}", tag, result);
            return new ReloadResult(true, result == null ? "执行成功" : result);
        } catch (Exception e) {
            log.error("热更新项 [{}] 执行失败", tag, e);
            return new ReloadResult(false, "执行失败: " + e.getMessage());
        }
    }

    /** 当前时间戳标识（用于 sys_reload_item.identification，方便页面对比触发时间） */
    public static String nextIdentification() {
        return String.valueOf(System.currentTimeMillis());
    }

    /** 热更新触发时间格式化辅助 */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }
}
