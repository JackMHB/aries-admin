import { request } from '../request';

/** 分页查询字段级变更轨迹 */
export function fetchGetDataTracerList(params: { dataId: number; type: number; current: number; size: number }) {
  return request<Api.DataTracerManage.TracerList>({
    url: '/api/v1/system/data-tracers/page',
    method: 'get',
    params
  });
}
