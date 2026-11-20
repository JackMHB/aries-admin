import { request } from '../request';

/** 分页查询定时任务 */
export function fetchGetJobList(params?: Api.SystemManage.JobSearchParams) {
  return request<Api.SystemManage.JobList>({
    url: '/api/v1/system/jobs',
    method: 'get',
    params
  });
}

/** 根据ID获取任务详情 */
export function fetchGetJobById(id: number) {
  return request<Api.SystemManage.Job>({
    url: `/api/v1/system/jobs/${id}`,
    method: 'get'
  });
}

/** 新增定时任务 */
export function fetchAddJob(data: Partial<Api.SystemManage.Job>) {
  return request({
    url: '/api/v1/system/jobs',
    method: 'post',
    data
  });
}

/** 更新定时任务 */
export function fetchUpdateJob(data: Partial<Api.SystemManage.Job>) {
  return request({
    url: '/api/v1/system/jobs',
    method: 'put',
    data
  });
}

/** 删除定时任务 */
export function fetchDeleteJob(id: number) {
  return request({
    url: `/api/v1/system/jobs/${id}`,
    method: 'delete'
  });
}

/** 批量删除定时任务 */
export function fetchDeleteJobs(ids: number[]) {
  return request({
    url: '/api/v1/system/jobs/batch',
    method: 'delete',
    data: ids
  });
}

/** 修改任务状态 */
export function fetchChangeJobStatus(data: { id: number; status: string }) {
  return request({
    url: '/api/v1/system/jobs/status',
    method: 'put',
    data
  });
}

/** 立即执行一次 */
export function fetchRunJob(data: { id: number; jobGroup?: string }) {
  return request({
    url: '/api/v1/system/jobs/executions',
    method: 'put',
    data
  });
}

/** 校验Cron表达式 */
export function fetchCheckCron(cronExpression: string) {
  return request<boolean>({
    url: '/api/v1/system/jobs/check-cron',
    method: 'get',
    params: { cronExpression }
  });
}

/** 分页查询任务日志 */
export function fetchGetJobLogList(params?: Api.SystemManage.JobLogSearchParams) {
  return request<Api.SystemManage.JobLogList>({
    url: '/api/v1/system/job-logs',
    method: 'get',
    params
  });
}

/** 删除任务日志 */
export function fetchDeleteJobLog(id: number) {
  return request({
    url: `/api/v1/system/job-logs/${id}`,
    method: 'delete'
  });
}

/** 批量删除任务日志 */
export function fetchDeleteJobLogs(ids: number[]) {
  return request({
    url: '/api/v1/system/job-logs/batch',
    method: 'delete',
    data: ids
  });
}

/** 清空任务日志 */
export function fetchCleanJobLog() {
  return request({
    url: '/api/v1/system/job-logs',
    method: 'delete'
  });
}
