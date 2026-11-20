import { fetchGetPublicSysSetting } from '@/service/api/system-setting';
import { useSiteStore } from '@/store/modules/site';
import { useThemeStore } from '@/store/modules/theme';
import { applyDisableDevtoolGuard } from '@/utils/disable-devtool-guard';

/** 从公开配置同步站点信息、水印等到全局 store */
export async function syncPublicSiteConfig() {
  const siteStore = useSiteStore();
  const themeStore = useThemeStore();
  const { data, error } = await fetchGetPublicSysSetting();
  if (error || !data) return null;

  siteStore.applyPublicConfig(data);

  if (typeof data.watermarkEnabled === 'boolean') {
    themeStore.watermark.visible = data.watermarkEnabled;
  }
  if (typeof data.watermarkText === 'string' && data.watermarkText) {
    themeStore.watermark.text = data.watermarkText;
  }
  if (typeof data.disableDevtoolEnabled === 'boolean') {
    applyDisableDevtoolGuard(data.disableDevtoolEnabled);
  }

  return data;
}
