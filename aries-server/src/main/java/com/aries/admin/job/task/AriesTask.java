package com.aries.admin.job.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 定时任务示例（Quartz 白名单包内：规范 10.4.1「动态执行白名单」，
 * 仅本包内的 Bean 可被 sys_job 的调用目标反射执行）
 *
 * <p>调用目标示例：
 * ariesTask.noParams()
 * ariesTask.params('hello')
 * ariesTask.multipleParams('hello', true, 1L, 2.5D, 3)</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-09
 */
@Slf4j
@Component("ariesTask")
public class AriesTask {

    public void multipleParams(String s, Boolean b, Long l, Double d, Integer i) {
        log.info("执行多参方法：字符串={}, 布尔={}, 长整型={}, 浮点={}, 整形={}", s, b, l, d, i);
    }

    public void params(String params) {
        log.info("执行有参方法：{}", params);
    }

    public void noParams() {
        log.info("执行无参方法");
    }
}
