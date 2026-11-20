import DisableDevtool from 'disable-devtool';
import { localStg } from '@/utils/storage';

const DISABLE_DEVTOOL_KEY = 'disableDevtoolEnabled';

let guardStarted = false;

export function cacheDisableDevtoolConfig(enabled: boolean) {
  localStg.set(DISABLE_DEVTOOL_KEY, enabled);
}

export function clearDisableDevtoolConfig() {
  localStg.set(DISABLE_DEVTOOL_KEY, false);
}

export function getDisableDevtoolConfig(): boolean {
  return Boolean(localStg.get(DISABLE_DEVTOOL_KEY));
}

/** 根据配置启用/关闭前端反调试（F12、右键菜单等） */
export function applyDisableDevtoolGuard(enabled?: boolean) {
  const shouldEnable = enabled ?? getDisableDevtoolConfig();
  cacheDisableDevtoolConfig(shouldEnable);

  if (!shouldEnable) {
    guardStarted = false;
    return;
  }

  if (guardStarted) return;
  guardStarted = true;

  DisableDevtool({
    disableMenu: true,
    clearLog: true,
    ondevtoolopen(_type, next) {
      window.$message?.warning('当前系统已禁止打开开发者工具');
      next();
    }
  });
}
