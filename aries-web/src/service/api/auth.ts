import { request } from '../request';

/**
 * 登录
 */
export function fetchLogin(data: {
  username: string;
  password: string;
  captcha?: string;
  captchaUuid?: string;
  rememberMe?: boolean;
  loginType?: string;
}) {
  return request<Api.Auth.LoginToken>({
    url: '/api/v1/auth/login',
    method: 'post',
    data: {
      loginType: 'pc',
      ...data
    }
  });
}

/** 获取用户信息 */
export function fetchGetUserInfo() {
  return request<Api.Auth.UserInfo>({
    url: '/api/v1/auth/me',
    method: 'get'
  });
}

/**
 * 刷新 token（Sa-Token 会话续期）
 */
export function fetchRefreshToken() {
  return request<Api.Auth.LoginToken>({
    url: '/api/v1/auth/refresh',
    method: 'post'
  });
}

/** 退出登录 */
export function fetchLogout() {
  return request({
    url: '/api/v1/auth/logout',
    method: 'post'
  });
}

/** 获取验证码 */
export function fetchCaptcha() {
  return request<Api.Auth.CaptchaData>({
    url: '/api/v1/auth/captcha',
    method: 'get'
  });
}

/** 注册页配置 */
export function fetchRegisterConfig() {
  return request<{
    registerEnabled?: boolean;
    needCaptcha?: boolean;
    needEmail?: boolean;
    agreement?: string;
  }>({
    url: '/api/v1/auth/register-config',
    method: 'get'
  });
}

/** 用户注册 */
export function fetchRegister(data: {
  username: string;
  password: string;
  confirmPassword: string;
  email?: string;
  captcha?: string;
  captchaUuid?: string;
  agreeAgreement?: boolean;
}) {
  return request<{ username: string; needEmailVerify: boolean; message: string }>({
    url: '/api/v1/auth/register',
    method: 'post',
    data
  });
}

/**
 * 修改密码
 *
 * @param oldPassword 旧密码
 * @param newPassword 新密码
 */
export function fetchChangePassword(oldPassword: string, newPassword: string) {
  return request({
    url: '/api/v1/auth/changePassword',
    method: 'post',
    data: {
      oldPassword,
      newPassword
    }
  });
}

/**
 * return custom backend error
 *
 * @param code error code
 * @param msg error message
 */
export function fetchCustomBackendError(code: string, msg: string) {
  return request({ url: '/api/v1/auth/error', params: { code, msg } });
}
