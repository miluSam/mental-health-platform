import { request } from '../request';

/**
 * 认证相关API
 */
export function fetchLogin(data: Api.Auth.LoginRequest) {
  return request<Api.Auth.LoginResponse>({
    url: '/auth/login',
    method: 'post',
    data
  });
}

export function fetchRegisterStudent(data: Api.Auth.StudentRegisterRequest) {
  return request<null>({
    url: '/auth/register/student',
    method: 'post',
    data
  });
}

export function fetchRegisterTeacher(data: Api.Auth.TeacherRegisterRequest) {
  return request<null>({
    url: '/auth/register/teacher',
    method: 'post',
    data
  });
}

export function fetchRefreshToken(data: Api.Auth.RefreshTokenRequest) {
  return request<Api.Auth.LoginResponse>({
    url: '/auth/refresh',
    method: 'post',
    data
  });
}

export function fetchLogout() {
  return request<null>({
    url: '/auth/logout',
    method: 'post'
  });
}
