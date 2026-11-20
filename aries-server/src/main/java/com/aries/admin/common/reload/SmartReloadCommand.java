package com.aries.admin.common.reload;

/**
 * 配置热更新命令：组件实现本接口并在构造后注册到 {@link SmartReloadManager}，
 * 管理页触发对应 tag 即时执行 {@link #reload}。
 *
 * @author aries
 */
public interface SmartReloadCommand {

    /** 热更新项标识（对应 sys_reload_item.tag） */
    String tag();

    /** 执行重载，返回结果描述（成功/失败原因），写入 sys_reload_item.last_result */
    String reload(String args);
}
