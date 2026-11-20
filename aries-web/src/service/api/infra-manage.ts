import { request } from '../request';

/**
 * 分页查询应用心跳记录
 */
export function fetchGetHeartbeatList(params: { current: number; size: number }) {
  return request<Api.InfraManage.HeartbeatList>({
    url: '/api/v1/system/heartbeats/page',
    method: 'get',
    params
  });
}

/**
 * 分页查询配置热更新项
 */
export function fetchGetReloadList(params: { current: number; size: number }) {
  return request<Api.InfraManage.ReloadList>({
    url: '/api/v1/system/reloads/page',
    method: 'get',
    params
  });
}

/**
 * 触发指定热更新项执行
 */
export function fetchExecReload(tag: string) {
  return request<string>({
    url: '/api/v1/system/reloads/executions',
    method: 'post',
    data: { tag }
  });
}
