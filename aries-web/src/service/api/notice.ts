import { request } from '../request';

// ==================== 管理端 ====================

/** 通知列表（含可见范围） */
export function fetchGetNoticeList(params?: { title?: string; noticeType?: string }) {
  return request<Api.NoticeManage.Notice[]>({
    url: '/api/v1/system/notices/page',
    method: 'get',
    params
  });
}

/** 保存通知（新增/更新，含可见范围） */
export function fetchSaveNotice(data: Partial<Api.NoticeManage.Notice>) {
  return request<null>({
    url: '/api/v1/system/notices',
    method: 'post',
    data
  });
}

/** 更新通知 */
export function fetchUpdateNotice(data: Partial<Api.NoticeManage.Notice>) {
  return request<null>({
    url: '/api/v1/system/notices',
    method: 'put',
    data
  });
}

/** 删除通知 */
export function fetchDeleteNotice(id: number) {
  return request<null>({
    url: `/api/v1/system/notices/${id}`,
    method: 'delete'
  });
}

// ==================== 用户端 ====================

/** 当前用户可见通知 */
export function fetchGetMyVisibleNotices() {
  return request<Api.NoticeManage.Notice[]>({
    url: '/api/v1/my-notices/visible',
    method: 'get'
  });
}

/** 未读通知 */
export function fetchGetMyUnreadNotices() {
  return request<Api.NoticeManage.Notice[]>({
    url: '/api/v1/my-notices/unread',
    method: 'get'
  });
}

/** 查看通知（计数+已读） */
export function fetchViewNotice(id: number) {
  return request<Api.NoticeManage.Notice>({
    url: `/api/v1/my-notices/${id}/view`,
    method: 'get'
  });
}

/** 全部已读 */
export function fetchReadAllNotices() {
  return request<number>({
    url: '/api/v1/my-notices/read-all',
    method: 'post'
  });
}
