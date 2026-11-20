import {request} from '../request';

/** get role list */
export function fetchGetRoleList(params?: Api.SystemManage.RoleSearchParams) {
  return request<Api.SystemManage.RoleList>({
    url: '/api/v1/system/roles',
    method: 'get',
    params
  });
}

/**
 * get all roles
 *
 * these roles are all enabled
 */
export function fetchGetAllRoles() {
  return request<Api.SystemManage.AllRole[]>({
    url: '/api/v1/system/roles/optionselect',
    method: 'get'
  });
}

/** get user list */
export function fetchGetUserList(params?: Api.SystemManage.UserSearchParams) {
  return request<Api.SystemManage.UserList>({
    url: '/api/v1/system/users',
    method: 'get',
    params
  });
}

/** get menu list */
export function fetchGetMenuList() {
  return request<Api.SystemManage.Menu[]>({
    url: '/api/v1/system/menus/tree',
    method: 'get'
  });
}

// 别名，为了兼容不同的调用方式
export function fetchGetMenusList() {
  return fetchGetMenuList();
}

/** get all pages */
export function fetchGetAllPages() {
  return request<string[]>({
    url: '/systemManage/getAllPages',
    method: 'get'
  });
}

/** get menu tree */
export function fetchGetMenuTree() {
  return request<Api.SystemManage.MenuTree[]>({
    url: '/api/v1/system/menus/tree',
    method: 'get'
  });
}

/**
 * 获取所有用户
 */
export function fetchGetAllUsers() {
  return request<Api.SystemManage.User[]>({
    url: '/api/v1/system/users/all',
    method: 'get'
  });
}

/**
 * 根据ID获取用户详情
 */
export function fetchGetUserById(id: number) {
  return request<Api.SystemManage.User>({
    url: `/api/v1/system/users/${id}`,
    method: 'get'
  });
}

/**
 * 新增用户
 */
export function fetchAddUser(data: Partial<Api.SystemManage.User>) {
  return request({
    url: '/api/v1/system/users',
    method: 'post',
    data
  });
}

/**
 * 更新用户
 */
export function fetchUpdateUser(data: Partial<Api.SystemManage.User>) {
  return request({
    url: '/api/v1/system/users',
    method: 'put',
    data
  });
}

/**
 * 删除用户
 */
export function fetchDeleteUser(id: number) {
  return request({
    url: `/api/v1/system/users/${id}`,
    method: 'delete'
  });
}

/**
 * 批量删除用户
 */
export function fetchDeleteUsers(ids: number[]) {
  return request({
    url: '/api/v1/system/users/batch',
    method: 'delete',
    data: ids
  });
}

/**
 * 重置用户密码
 */
export function fetchResetUserPassword(userId: number, password: string) {
  return request({
    url: '/api/v1/system/users/password',
    method: 'put',
    data: {id: userId, password}
  });
}

/**
 * 修改用户状态
 */
export function fetchChangeUserStatus(userId: number, status: number) {
  return request({
    url: '/api/v1/system/users/status',
    method: 'put',
    data: {id: userId, status}
  });
}

/**
 * 分配用户角色
 */
export function fetchAssignUserRoles(userId: number, roleIds: number[]) {
  return request({
    url: '/api/v1/system/users/roles',
    method: 'put',
    data: {id: userId, roleIds}
  });
}

/**
 * 分配用户部门
 */
export function fetchAssignUserDepts(userId: number, deptIds: number[]) {
  return request({
    url: '/api/v1/system/users/depts',
    method: 'put',
    data: {id: userId, deptIds}
  });
}

/**
 * 分配用户岗位
 */
export function fetchAssignUserPosts(userId: number, postIds: number[]) {
  return request({
    url: '/api/v1/system/users/posts',
    method: 'put',
    data: {id: userId, postIds}
  });
}

/**
 * 校验用户名是否唯一
 */
export function fetchCheckUsernameUnique(username: string, userId?: number) {
  return request<boolean>({
    url: '/api/v1/system/users/check-username-unique',
    method: 'get',
    params: {username, userId}
  });
}

/**
 * 校验邮箱是否唯一
 */
export function fetchCheckEmailUnique(email: string, userId?: number) {
  return request<boolean>({
    url: '/api/v1/system/users/check-email-unique',
    method: 'get',
    params: {email, userId}
  });
}

/**
 * 校验手机号是否唯一
 */
export function fetchCheckPhoneUnique(phone: string, userId?: number) {
  return request<boolean>({
    url: '/api/v1/system/users/check-phone-unique',
    method: 'get',
    params: {phone, userId}
  });
}

/**
 * 查询所有正常状态的角色
 */
export function fetchGetNormalRoles() {
  return request<Api.SystemManage.AllRole[]>({
    url: '/api/v1/system/roles/options',
    method: 'get'
  });
}

/**
 * 根据ID获取角色详情
 */
export function fetchGetRoleById(id: number) {
  return request<Api.SystemManage.Role>({
    url: `/api/v1/system/roles/${id}`,
    method: 'get'
  });
}

/**
 * 新增角色
 */
export function fetchAddRole(data: Partial<Api.SystemManage.Role>) {
  return request({
    url: '/api/v1/system/roles',
    method: 'post',
    data
  });
}

/**
 * 更新角色
 */
export function fetchUpdateRole(data: Partial<Api.SystemManage.Role>) {
  return request({
    url: '/api/v1/system/roles',
    method: 'put',
    data
  });
}

/**
 * 删除角色
 */
export function fetchDeleteRole(id: number) {
  return request({
    url: `/api/v1/system/roles/${id}`,
    method: 'delete'
  });
}

/**
 * 批量删除角色
 */
export function fetchDeleteRoles(ids: number[]) {
  return request({
    url: '/api/v1/system/roles/batch',
    method: 'delete',
    data: ids
  });
}

/**
 * 修改角色状态
 */
export function fetchChangeRoleStatus(roleId: number, status: number) {
  return request({
    url: '/api/v1/system/roles/status',
    method: 'put',
    data: {id: roleId, status}
  });
}

/**
 * 分配角色菜单权限
 */
export function fetchAssignRoleMenus(roleId: number, menuIds: number[]) {
  return request({
    url: '/api/v1/system/roles/menus',
    method: 'put',
    data: {id: roleId, menuIds}
  });
}

/**
 * 分配角色数据权限
 */
export function fetchAssignRoleDepts(roleId: number, deptIds: number[]) {
  return request({
    url: '/api/v1/system/roles/depts',
    method: 'put',
    data: {id: roleId, deptIds}
  });
}

/**
 * 校验角色编码是否唯一
 */
export function fetchCheckRoleCodeUnique(roleCode: string, roleId?: number) {
  return request<boolean>({
    url: '/api/v1/system/roles/check-role-code-unique',
    method: 'get',
    params: {roleCode, roleId}
  });
}

/**
 * 校验角色权限字符是否唯一
 */
export function fetchCheckRoleKeyUnique(roleKey: string, roleId?: number) {
  return request<boolean>({
    url: '/api/v1/system/roles/check-role-key-unique',
    method: 'get',
    params: {roleKey, roleId}
  });
}

/**
 * 根据用户ID查询菜单
 */
export function fetchGetMenusByUserId(userId: number) {
  return request<Api.SystemManage.Menu[]>({
    url: `/api/v1/system/menus/user/${userId}`,
    method: 'get'
  });
}

/**
 * 根据角色ID查询菜单
 */
export function fetchGetMenusByRoleId(roleId: number) {
  return request<Api.SystemManage.Menu[]>({
    url: `/api/v1/system/menus/role/${roleId}`,
    method: 'get'
  });
}

/**
 * 根据用户ID查询权限
 */
export function fetchGetPermsByUserId(userId: number) {
  return request<string[]>({
    url: `/api/v1/system/menus/permissions/${userId}`,
    method: 'get'
  });
}

/**
 * 根据ID获取菜单详情
 */
export function fetchGetMenuById(id: number) {
  return request<Api.SystemManage.Menu>({
    url: `/api/v1/system/menus/${id}`,
    method: 'get'
  });
}

/**
 * 新增菜单
 */
export function fetchAddMenu(data: Partial<Api.SystemManage.Menu>) {
  return request({
    url: '/api/v1/system/menus',
    method: 'post',
    data
  });
}

/**
 * 更新菜单
 */
export function fetchUpdateMenu(data: Partial<Api.SystemManage.Menu>) {
  return request({
    url: '/api/v1/system/menus',
    method: 'put',
    data
  });
}

/**
 * 删除菜单
 */
export function fetchDeleteMenu(id: number) {
  return request({
    url: `/api/v1/system/menus/${id}`,
    method: 'delete'
  });
}

/**
 * 批量删除菜单
 */
export function fetchDeleteMenus(ids: number[]) {
  return request({
    url: '/api/v1/system/menus/batch',
    method: 'delete',
    data: ids
  });
}

/**
 * 校验菜单编码是否唯一
 */
export function fetchCheckMenuCodeUnique(menuCode: string, menuId?: number) {
  return request<boolean>({
    url: '/api/v1/system/menus/check-menu-code-unique',
    method: 'get',
    params: {menuCode, menuId}
  });
}

/**
 * 校验权限标识是否唯一
 */
export function fetchCheckPermsUnique(perms: string, menuId?: number) {
  return request<boolean>({
    url: '/api/v1/system/menus/check-perms-unique',
    method: 'get',
    params: {perms, menuId}
  });
}

/**
 * 获取部门列表
 */
export function fetchGetDeptList() {
  return request<Api.SystemManage.Dept[]>({
    url: '/api/v1/system/depts/tree',
    method: 'get'
  });
}

/**
 * 查询部门树结构
 */
export function fetchGetDeptTree(params?: { deptName?: string; status?: number }) {
  return request<Api.SystemManage.DeptTree[]>({
    url: '/api/v1/system/depts/tree',
    method: 'get',
    params
  });
}

/**
 * 根据用户ID查询部门
 */
export function fetchGetDeptsByUserId(userId: number) {
  return request<Api.SystemManage.Dept[]>({
    url: `/api/v1/system/depts/user/${userId}`,
    method: 'get'
  });
}

/**
 * 根据角色ID查询部门
 */
export function fetchGetDeptsByRoleId(roleId: number) {
  return request<Api.SystemManage.Dept[]>({
    url: `/api/v1/system/depts/role/${roleId}`,
    method: 'get'
  });
}

/**
 * 根据ID获取部门详情
 */
export function fetchGetDeptById(id: number) {
  return request<Api.SystemManage.Dept>({
    url: `/api/v1/system/depts/${id}`,
    method: 'get'
  });
}

/**
 * 新增部门
 */
export function fetchAddDept(data: Partial<Api.SystemManage.Dept>) {
  return request({
    url: '/api/v1/system/depts',
    method: 'post',
    data
  });
}

/**
 * 更新部门
 */
export function fetchUpdateDept(data: Partial<Api.SystemManage.Dept>) {
  return request({
    url: '/api/v1/system/depts',
    method: 'put',
    data
  });
}

/**
 * 删除部门
 */
export function fetchDeleteDept(id: number) {
  return request({
    url: `/api/v1/system/depts/${id}`,
    method: 'delete'
  });
}

/**
 * 批量删除部门
 */
export function fetchDeleteDepts(ids: number[]) {
  return request({
    url: '/api/v1/system/depts/batch',
    method: 'delete',
    data: ids
  });
}

/**
 * 校验部门编码是否唯一
 */
export function fetchCheckDeptCodeUnique(deptCode: string, deptId?: number) {
  return request<boolean>({
    url: '/api/v1/system/depts/check-dept-code-unique',
    method: 'get',
    params: {deptCode, deptId}
  });
}

/**
 * 校验部门名称是否唯一
 */
export function fetchCheckDeptNameUnique(deptName: string, deptId?: number) {
  return request<boolean>({
    url: '/api/v1/system/depts/check-dept-name-unique',
    method: 'get',
    params: {deptName, deptId}
  });
}

/**
 * 分页查询岗位列表
 */
export function fetchGetPostList(params?: Api.SystemManage.PostSearchParams) {
  return request<Api.SystemManage.PostList>({
    url: '/api/v1/system/posts',
    method: 'get',
    params
  });
}

/**
 * 查询所有正常状态的岗位
 */
export function fetchGetNormalPosts() {
  return request<Api.SystemManage.Post[]>({
    url: '/api/v1/system/posts/options',
    method: 'get'
  });
}

/**
 * 根据用户ID查询岗位
 */
export function fetchGetPostsByUserId(userId: number) {
  return request<Api.SystemManage.Post[]>({
    url: `/api/v1/system/posts/user/${userId}`,
    method: 'get'
  });
}

/**
 * 根据ID获取岗位详情
 */
export function fetchGetPostById(id: number) {
  return request<Api.SystemManage.Post>({
    url: `/api/v1/system/posts/${id}`,
    method: 'get'
  });
}

/**
 * 新增岗位
 */
export function fetchAddPost(data: Partial<Api.SystemManage.Post>) {
  return request({
    url: '/api/v1/system/posts',
    method: 'post',
    data
  });
}

/**
 * 更新岗位
 */
export function fetchUpdatePost(data: Partial<Api.SystemManage.Post>) {
  return request({
    url: '/api/v1/system/posts',
    method: 'put',
    data
  });
}

/**
 * 删除岗位
 */
export function fetchDeletePost(id: number) {
  return request({
    url: `/api/v1/system/posts/${id}`,
    method: 'delete'
  });
}

/**
 * 批量删除岗位
 */
export function fetchDeletePosts(ids: number[]) {
  return request({
    url: '/api/v1/system/posts/batch',
    method: 'delete',
    data: ids
  });
}

/**
 * 校验岗位编码是否唯一
 */
export function fetchCheckPostCodeUnique(postCode: string, postId?: number) {
  return request<boolean>({
    url: '/api/v1/system/posts/check-post-code-unique',
    method: 'get',
    params: {postCode, postId}
  });
}

/**
 * 校验岗位名称是否唯一
 */
export function fetchCheckPostNameUnique(postName: string, postId?: number) {
  return request<boolean>({
    url: '/api/v1/system/posts/check-post-name-unique',
    method: 'get',
    params: {postName, postId}
  });
}

/**
 * 修改岗位状态
 */
export function fetchChangePostStatus(postId: number, status: number) {
  return request({
    url: '/api/v1/system/posts/status',
    method: 'put',
    data: {id: postId, status}
  });
}

// ==================== 字典管理 ====================

/**
 * 获取字典树形数据
 */
export function fetchGetDictTree() {
  return request<any[]>({
    url: '/api/v1/system/dicts/tree',
    method: 'get'
  });
}

// ==================== 字典类型管理 ====================

/**
 * 根据ID获取字典类型详情
 */
export function fetchGetDictTypeById(id: number) {
  return request<Api.SystemManage.DictType>({
    url: `/api/v1/system/dicts/type/${id}`,
    method: 'get'
  });
}

/**
 * 新增字典类型
 */
export function fetchAddDictType(data: Partial<Api.SystemManage.DictType>) {
  return request({
    url: '/api/v1/system/dicts/type',
    method: 'post',
    data
  });
}

/**
 * 更新字典类型
 */
export function fetchUpdateDictType(data: Partial<Api.SystemManage.DictType>) {
  return request({
    url: '/api/v1/system/dicts/type',
    method: 'put',
    data
  });
}

/**
 * 删除字典类型
 */
export function fetchDeleteDictType(id: number) {
  return request({
    url: `/api/v1/system/dicts/type/${id}`,
    method: 'delete'
  });
}

/**
 * 校验字典类型是否唯一
 */
export function fetchCheckDictTypeUnique(dictType: string, dictTypeId?: number) {
  return request<boolean>({
    url: '/api/v1/system/dicts/type/check-unique',
    method: 'get',
    params: {dictType, dictTypeId}
  });
}

/**
 * 校验字典名称是否唯一
 */
export function fetchCheckDictNameUnique(dictName: string, dictTypeId?: number) {
  return request<boolean>({
    url: '/api/v1/system/dicts/type/check-name-unique',
    method: 'get',
    params: {dictName, dictTypeId}
  });
}

// ==================== 字典数据管理 ====================

/**
 * 根据ID获取字典数据详情
 */
export function fetchGetDictDataById(id: number) {
  return request<Api.SystemManage.DictData>({
    url: `/api/v1/system/dicts/data/${id}`,
    method: 'get'
  });
}

/**
 * 新增字典数据
 */
export function fetchAddDictData(data: Partial<Api.SystemManage.DictData>) {
  return request({
    url: '/api/v1/system/dicts/data',
    method: 'post',
    data
  });
}

/**
 * 更新字典数据
 */
export function fetchUpdateDictData(data: Partial<Api.SystemManage.DictData>) {
  return request({
    url: '/api/v1/system/dicts/data',
    method: 'put',
    data
  });
}

/**
 * 删除字典数据
 */
export function fetchDeleteDictData(id: number) {
  return request({
    url: `/api/v1/system/dicts/data/${id}`,
    method: 'delete'
  });
}

/**
 * 校验字典值是否唯一
 */
export function fetchCheckDictValueUnique(dictType: string, dictValue: string, dictDataId?: number) {
  return request<boolean>({
    url: '/api/v1/system/dicts/data/check-value-unique',
    method: 'get',
    params: {dictType, dictValue, dictDataId}
  });
}

// ==================== 字典缓存管理 ====================

/**
 * 刷新所有字典缓存
 */
export function fetchRefreshAllDictCache() {
  return request({
    url: '/api/v1/system/dicts/cache',
    method: 'delete'
  });
}

/**
 * 刷新字典类型缓存
 */
export function fetchRefreshDictTypeCache() {
  return request({
    url: '/api/v1/system/dicts/cache/type',
    method: 'delete'
  });
}

/**
 * 刷新字典数据缓存
 */
export function fetchRefreshDictDataCache() {
  return request({
    url: '/api/v1/system/dicts/cache/data',
    method: 'delete'
  });
}

// ==================== 其他模块缓存管理 ====================

/**
 * 刷新菜单缓存
 */
export function fetchRefreshMenuCache() {
  return request({
    url: '/api/v1/system/menus/cache',
    method: 'delete'
  });
}

/**
 * 刷新部门缓存
 */
export function fetchRefreshDeptCache() {
  return request({
    url: '/api/v1/system/depts/cache',
    method: 'delete'
  });
}

/**
 * 刷新角色缓存
 */
export function fetchRefreshRoleCache() {
  return request({
    url: '/api/v1/system/roles/cache',
    method: 'delete'
  });
}

/**
 * 刷新岗位缓存
 */
export function fetchRefreshPostCache() {
  return request({
    url: '/api/v1/system/posts/cache',
    method: 'delete'
  });
}

