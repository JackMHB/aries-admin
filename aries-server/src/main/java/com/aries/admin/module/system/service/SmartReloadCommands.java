package com.aries.admin.module.system.service;

import com.aries.admin.common.reload.SmartReloadCommand;
import com.aries.admin.common.reload.SmartReloadManager;
import com.aries.admin.module.system.entity.SysReloadItem;
import com.aries.admin.module.system.mapper.SysReloadItemMapper;
import com.aries.admin.security.crypto.AriesCryptoServiceImpl;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 热更新命令装配：注册系统内置热更新项并确保 sys_reload_item 有对应行。
 *
 * @author aries
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmartReloadCommands {

    public static final String TAG_CRYPTO_KEYS = "cryptoKeys";
    public static final String TAG_CONFIG_CACHE = "configCache";

    private final SmartReloadManager reloadManager;
    private final AriesCryptoServiceImpl cryptoService;
    private final ISysConfigService sysConfigService;
    private final SysReloadItemMapper reloadItemMapper;

    @PostConstruct
    public void register() {
        reloadManager.register(new SmartReloadCommand() {
            @Override
            public String tag() {
                return TAG_CRYPTO_KEYS;
            }

            @Override
            public String reload(String args) {
                cryptoService.reloadKeys();
                return "加密密钥已从 sys_config 重载（算法切换/密钥轮换即时生效）";
            }
        });

        reloadManager.register(new SmartReloadCommand() {
            @Override
            public String tag() {
                return TAG_CONFIG_CACHE;
            }

            @Override
            public String reload(String args) {
                sysConfigService.refreshCache();
                return "系统配置 Redis 缓存已清空，下次读取重新加载";
            }
        });

        ensureItem(TAG_CRYPTO_KEYS, "加密密钥重载");
        ensureItem(TAG_CONFIG_CACHE, "系统配置缓存刷新");
    }

    private void ensureItem(String tag, String itemName) {
        if (reloadItemMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysReloadItem>()
                        .eq(SysReloadItem::getTag, tag)) > 0) {
            return;
        }
        SysReloadItem item = new SysReloadItem();
        item.setTag(tag);
        item.setItemName(itemName);
        item.setArgs("");
        item.setIdentification(SmartReloadManager.nextIdentification());
        item.setLastResult("待首次执行");
        item.setCreateTime(LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());
        item.setIsDeleted(0);
        reloadItemMapper.insert(item);
        log.info("热更新项种子已创建: {} ({})", itemName, tag);
    }
}
