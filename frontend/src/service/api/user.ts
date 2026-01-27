import { request } from '../request';

/**
 * 用户个人中心API
 */

/** 获取当前用户个人信息 */
export function fetchUserProfile() {
  return request<Api.User.UserProfile>({
    url: '/user/profile',
    method: 'get'
  });
}

/** 更新个人信息 */
export function updateUserProfile(data: Api.User.UserProfileRequest) {
  return request<null>({
    url: '/user/profile',
    method: 'put',
    data
  });
}

/** 修改密码 */
export function changePassword(data: Api.User.ChangePasswordRequest) {
  return request<null>({
    url: '/user/password',
    method: 'post',
    data
  });
}

/** 获取测评历史 */
export function fetchAssessmentHistory() {
  return request<Api.User.AssessmentHistory[]>({
    url: '/user/assessments/history',
    method: 'get'
  });
}

/** 获取干预记录 */
export function fetchInterventionRecords() {
  return request<Api.User.InterventionRecord[]>({
    url: '/user/interventions',
    method: 'get'
  });
}
