import { request } from '../request';

// ==================== 管理端 ====================

/** 目录树 */
export function fetchGetCatalogTree() {
  return request<Api.HelpDocManage.Catalog[]>({
    url: '/api/v1/system/help-docs/catalogs/tree',
    method: 'get'
  });
}

/** 保存目录（新增/更新） */
export function fetchSaveCatalog(data: Partial<Api.HelpDocManage.Catalog>) {
  return request<null>({
    url: '/api/v1/system/help-docs/catalogs',
    method: 'post',
    data
  });
}

/** 删除目录 */
export function fetchDeleteCatalog(id: number) {
  return request<null>({
    url: `/api/v1/system/help-docs/catalogs/${id}`,
    method: 'delete'
  });
}

/** 文档列表（按目录） */
export function fetchGetHelpDocList(catalogId?: number) {
  return request<Api.HelpDocManage.HelpDoc[]>({
    url: '/api/v1/system/help-docs/page',
    method: 'get',
    params: { catalogId }
  });
}

/** 保存文档（新增） */
export function fetchAddHelpDoc(data: Partial<Api.HelpDocManage.HelpDoc>) {
  return request<null>({
    url: '/api/v1/system/help-docs',
    method: 'post',
    data
  });
}

/** 保存文档（更新） */
export function fetchUpdateHelpDoc(data: Partial<Api.HelpDocManage.HelpDoc>) {
  return request<null>({
    url: '/api/v1/system/help-docs',
    method: 'put',
    data
  });
}

/** 删除文档 */
export function fetchDeleteHelpDoc(id: number) {
  return request<null>({
    url: `/api/v1/system/help-docs/${id}`,
    method: 'delete'
  });
}

// ==================== 浏览端 ====================

/** 浏览端目录树 */
export function fetchGetViewCatalogTree() {
  return request<Api.HelpDocManage.Catalog[]>({
    url: '/api/v1/help-docs/catalogs/tree',
    method: 'get'
  });
}

/** 浏览端文档列表 */
export function fetchGetViewDocList(catalogId?: number) {
  return request<Api.HelpDocManage.HelpDoc[]>({
    url: '/api/v1/help-docs',
    method: 'get',
    params: { catalogId }
  });
}

/** 浏览文档（PV/UV 计数） */
export function fetchViewHelpDoc(id: number) {
  return request<Api.HelpDocManage.HelpDoc>({
    url: `/api/v1/help-docs/${id}/view`,
    method: 'get'
  });
}
