import { request } from '../request';

/** 等保配置聚合读取 */
export function fetchGetLevel3Config() {
  return request<{
    loginFailMaxTimes: number;
    loginFailLockMinutes: number;
    activeTimeoutMinutes: number;
    twoFactorEnabled: boolean;
    passwordMinLength: number;
    regularChangePasswordMonths: number;
    notAllowRepeatTimes: number;
  }>({
    url: '/api/v1/system/level3-config',
    method: 'get'
  });
}

/** 保存等保配置 */
export function fetchSaveLevel3Config(data: {
  loginFailMaxTimes?: number;
  loginFailLockMinutes?: number;
  activeTimeoutMinutes?: number;
  twoFactorEnabled?: boolean;
  passwordMinLength?: number;
  regularChangePasswordMonths?: number;
  notAllowRepeatTimes?: number;
}) {
  return request<null>({
    url: '/api/v1/system/level3-config',
    method: 'put',
    data
  });
}
