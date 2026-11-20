import { request } from '../request';

/** 分页查询单号规则 */
export function fetchGetSerialNumberList(params: { current: number; size: number; businessName?: string }) {
  return request<Api.SerialNumberManage.SerialNumberList>({
    url: '/api/v1/system/serialNumbers/page',
    method: 'get',
    params
  });
}

/** 新增单号规则 */
export function fetchAddSerialNumber(data: Partial<Api.SerialNumberManage.SerialNumber>) {
  return request<null>({
    url: '/api/v1/system/serialNumbers',
    method: 'post',
    data
  });
}

/** 更新单号规则 */
export function fetchUpdateSerialNumber(data: Partial<Api.SerialNumberManage.SerialNumber>) {
  return request<null>({
    url: '/api/v1/system/serialNumbers',
    method: 'put',
    data
  });
}

/** 试生成（不落库） */
export function fetchPreviewSerialNumber(id: number) {
  return request<string>({
    url: `/api/v1/system/serialNumbers/preview/${id}`,
    method: 'get'
  });
}

/** 留痕记录分页（按业务名称倒序） */
export function fetchGetSerialRecords(businessName: string, params: { current: number; size: number }) {
  return request<Api.SerialNumberManage.SerialNumberRecordList>({
    url: `/api/v1/system/serialNumbers/records/${encodeURIComponent(businessName)}`,
    method: 'get',
    params
  });
}
