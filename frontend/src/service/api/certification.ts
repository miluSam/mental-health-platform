import { request } from '../request';

/**
 * 教师认证申请API
 */

/** 提交认证申请 */
export function submitCertificationApplication(data: Api.Certification.ApplyRequest) {
  return request<string>({
    url: '/teacher/certification/apply',
    method: 'post',
    data
  });
}

/** 获取我的认证申请列表 */
export function fetchMyApplications() {
  return request<Api.Certification.CertificationVO[]>({
    url: '/teacher/certification/my-applications',
    method: 'get'
  });
}

/** 获取申请详情 */
export function fetchApplicationDetail(id: number) {
  return request<Api.Certification.CertificationVO>({
    url: `/teacher/certification/${id}`,
    method: 'get'
  });
}

/**
 * 管理员认证审核API
 */

/** 获取认证申请列表 */
export function fetchCertificationList(params: {
  page?: number;
  size?: number;
  status?: string;
  certificationType?: string;
  keyword?: string;
}) {
  return request<Api.Common.PageResult<Api.Certification.CertificationVO>>({
    url: '/admin/certification/list',
    method: 'get',
    params
  });
}

/** 获取申请详情（管理员） */
export function fetchAdminApplicationDetail(id: number) {
  return request<Api.Certification.CertificationVO>({
    url: `/admin/certification/${id}`,
    method: 'get'
  });
}

/** 审核认证申请 */
export function reviewCertification(data: Api.Certification.ReviewRequest) {
  return request<string>({
    url: '/admin/certification/review',
    method: 'post',
    data
  });
}

/** 获取待审核数量 */
export function fetchPendingCount() {
  return request<number>({
    url: '/admin/certification/pending-count',
    method: 'get'
  });
}
