/** 常用 Quartz Cron 预设（秒 分 时 日 月 周） */
export interface CronPreset {
  label: string;
  cron: string;
}

export const CRON_PRESETS: CronPreset[] = [
  { label: '每10秒', cron: '0/10 * * * * ?' },
  { label: '每30秒', cron: '0/30 * * * * ?' },
  { label: '每1分钟', cron: '0 0/1 * * * ?' },
  { label: '每5分钟', cron: '0 0/5 * * * ?' },
  { label: '每10分钟', cron: '0 0/10 * * * ?' },
  { label: '每30分钟', cron: '0 0/30 * * * ?' },
  { label: '每1小时', cron: '0 0 0/1 * * ?' },
  { label: '每天0点', cron: '0 0 0 * * ?' },
  { label: '每天1点', cron: '0 0 1 * * ?' },
  { label: '每天8点', cron: '0 0 8 * * ?' },
  { label: '每天12点', cron: '0 0 12 * * ?' },
  { label: '每天18点', cron: '0 0 18 * * ?' },
  { label: '每周一0点', cron: '0 0 0 ? * MON' },
  { label: '每月1日0点', cron: '0 0 0 1 * ?' },
  { label: '每月最后一天0点', cron: '0 0 0 L * ?' }
];

/** 根据 cron 反查可读说明，未知则返回空 */
export function getCronLabel(cron?: string | null): string {
  if (!cron) return '';
  const hit = CRON_PRESETS.find(item => item.cron === cron.trim());
  return hit?.label || '';
}

export const CRON_PRESET_OPTIONS = CRON_PRESETS.map(item => ({
  label: `${item.label}（${item.cron}）`,
  value: item.cron
}));
