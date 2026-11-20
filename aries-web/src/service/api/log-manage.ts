import { request } from '../request';

// ==================== 操作日志管理 ====================

/** 分页查询操作日志列表 */
export function fetchGetOperLogList(params?: Api.LogManage.OperLogSearchParams) {
  return request<Api.LogManage.OperLogList>({
    url: '/api/v1/system/operation-logs',
    method: 'get',
    params
  });
}

/** 根据ID获取操作日志 */
export function fetchGetOperLogById(id: number) {
  return request<Api.LogManage.OperLog>({
    url: `/api/v1/system/operation-logs/${id}`,
    method: 'get'
  });
}

/** 删除操作日志 */
export function fetchDeleteOperLog(id: number) {
  return request({
    url: `/api/v1/system/operation-logs/${id}`,
    method: 'delete'
  });
}

/** 批量删除操作日志 */
export function fetchDeleteOperLogs(ids: number[]) {
  return request({
    url: '/api/v1/system/operation-logs/batch',
    method: 'delete',
    data: ids
  });
}

/** 清空操作日志 */
export function fetchCleanOperLog() {
  return request({
    url: '/api/v1/system/operation-logs',
    method: 'delete'
  });
}

/** 导出操作日志 */
export function fetchExportOperLog(data: Api.LogManage.OperLog) {
  return request<Api.LogManage.OperLog[]>({
    url: '/api/v1/system/operation-logs/export',
    method: 'post',
    data
  });
}

/** 导出操作日志为Excel文件 */
export function fetchExportOperLogExcel(data: Api.LogManage.OperLog) {
  return request({
    url: '/api/v1/system/operation-logs/export',
    method: 'post',
    data,
    responseType: 'blob'
  });
}

/** 根据用户名查询操作日志 */
export function fetchGetOperLogByUser(userName: string) {
  return request<Api.LogManage.OperLog[]>({
    url: `/api/v1/system/operation-logs/user/${userName}`,
    method: 'get'
  });
}

/** 根据操作类型查询操作日志 */
export function fetchGetOperLogByType(operType: number) {
  return request<Api.LogManage.OperLog[]>({
    url: `/api/v1/system/operation-logs/type/${operType}`,
    method: 'get'
  });
}

/** 根据状态查询操作日志 */
export function fetchGetOperLogByStatus(status: number) {
  return request<Api.LogManage.OperLog[]>({
    url: `/api/v1/system/operation-logs/status/${status}`,
    method: 'get'
  });
}

// ==================== 登录日志管理 ====================

/** 分页查询登录日志列表 */
export function fetchGetLoginLogList(params?: Api.LogManage.LoginLogSearchParams) {
  return request<Api.LogManage.LoginLogList>({
    url: '/api/v1/system/login-logs',
    method: 'get',
    params
  });
}

/** 根据ID获取登录日志 */
export function fetchGetLoginLogById(id: number) {
  return request<Api.LogManage.LoginLog>({
    url: `/api/v1/system/login-logs/${id}`,
    method: 'get'
  });
}

/** 删除登录日志 */
export function fetchDeleteLoginLog(id: number) {
  return request({
    url: `/api/v1/system/login-logs/${id}`,
    method: 'delete'
  });
}

/** 批量删除登录日志 */
export function fetchDeleteLoginLogs(ids: number[]) {
  return request({
    url: '/api/v1/system/login-logs/batch',
    method: 'delete',
    data: ids
  });
}

/** 清空登录日志 */
export function fetchCleanLoginLog() {
  return request({
    url: '/api/v1/system/login-logs',
    method: 'delete'
  });
}

/** 导出登录日志（支持GET请求参数） */
export function fetchExportLoginLog(data: Api.LogManage.LoginLog) {
  return request<Api.LogManage.LoginLog[]>({
    url: '/api/v1/system/login-logs/export',
    method: 'post',
    data
  });
}

/** 导出登录日志为Excel文件 */
export function fetchExportLoginLogExcel(data: Api.LogManage.LoginLog) {
  return request({
    url: '/api/v1/system/login-logs/export',
    method: 'post',
    data,
    responseType: 'blob'
  });
}

/** 根据用户名查询登录日志 */
export function fetchGetLoginLogByUser(userName: string) {
  return request<Api.LogManage.LoginLog[]>({
    url: `/api/v1/system/login-logs/user/${userName}`,
    method: 'get'
  });
}

/** 根据状态查询登录日志 */
export function fetchGetLoginLogByStatus(status: string) {
  return request<Api.LogManage.LoginLog[]>({
    url: `/api/v1/system/login-logs/status/${status}`,
    method: 'get'
  });
}

/** 根据IP地址查询登录日志 */
export function fetchGetLoginLogByIp(ipaddr: string) {
  return request<Api.LogManage.LoginLog[]>({
    url: `/api/v1/system/login-logs/ip/${ipaddr}`,
    method: 'get'
  });
}

// ==================== 接口日志管理 ====================

/** 分页查询接口日志列表 */
export function fetchGetApiLogList(params?: Api.LogManage.ApiLogSearchParams) {
  return request<Api.LogManage.ApiLogList>({
    url: '/api/v1/system/api-logs',
    method: 'get',
    params
  });
}

/** 根据ID获取接口日志 */
export function fetchGetApiLogById(id: number) {
  return request<Api.LogManage.ApiLog>({
    url: `/api/v1/system/api-logs/${id}`,
    method: 'get'
  });
}

/** 删除接口日志 */
export function fetchDeleteApiLog(id: number) {
  return request({
    url: `/api/v1/system/api-logs/${id}`,
    method: 'delete'
  });
}

/** 批量删除接口日志 */
export function fetchDeleteApiLogs(ids: number[]) {
  return request({
    url: '/api/v1/system/api-logs/batch',
    method: 'delete',
    data: ids
  });
}

/** 清空接口日志 */
export function fetchCleanApiLog() {
  return request({
    url: '/api/v1/system/api-logs',
    method: 'delete'
  });
}

/** 导出接口日志 */
export function fetchExportApiLog(data: Api.LogManage.ApiLog) {
  return request<Api.LogManage.ApiLog[]>({
    url: '/api/v1/system/api-logs/export',
    method: 'post',
    data
  });
}

/** 接口日志统计（图表） */
export function fetchGetApiLogStats(hours = 24) {
  return request<Api.LogManage.ApiLogStats>({
    url: '/api/v1/system/api-logs/stats',
    method: 'get',
    params: { hours }
  });
}
