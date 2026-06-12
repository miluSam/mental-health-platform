import { request } from '../request';

/**
 * 学生咨询预约API
 */

/** 获取可预约的咨询师列表 */
export function fetchCounselors() {
  return request<Api.Consultation.Counselor[]>({
    url: '/student/consultation/counselors',
    method: 'get'
  });
}

/** 创建咨询预约 */
export function createAppointment(data: Api.Consultation.AppointmentRequest) {
  return request<Api.Consultation.ConsultationDetail>({
    url: '/student/consultation/create',
    method: 'post',
    data
  });
}

/** 取消预约（学生） */
export function cancelStudentAppointment(consultationId: number) {
  return request<string>({
    url: `/student/consultation/${consultationId}/cancel`,
    method: 'post'
  });
}

/** 获取学生预约列表 */
export function fetchStudentAppointments(status?: string) {
  return request<Api.Consultation.ConsultationDetail[]>({
    url: '/student/consultation/list',
    method: 'get',
    params: { status }
  });
}

/** 获取预约详情（学生） */
export function fetchStudentAppointmentDetail(consultationId: number) {
  return request<Api.Consultation.ConsultationDetail>({
    url: `/student/consultation/${consultationId}`,
    method: 'get'
  });
}

/** 提交满意度评价 */
export function submitRating(consultationId: number, rating: number) {
  return request<string>({
    url: `/student/consultation/${consultationId}/rate`,
    method: 'post',
    params: { rating }
  });
}

/**
 * 教师咨询管理API
 */

/** 获取教师预约列表 */
export function fetchTeacherAppointments(status?: string) {
  return request<Api.Consultation.ConsultationDetail[]>({
    url: '/teacher/consultation/list',
    method: 'get',
    params: { status }
  });
}

/** 获取预约详情（教师） */
export function fetchTeacherAppointmentDetail(consultationId: number) {
  return request<Api.Consultation.ConsultationDetail>({
    url: `/teacher/consultation/${consultationId}`,
    method: 'get'
  });
}

/** 确认预约 */
export function confirmAppointment(consultationId: number) {
  return request<string>({
    url: `/teacher/consultation/${consultationId}/confirm`,
    method: 'post'
  });
}

/** 调整预约时间 */
export function adjustAppointmentTime(consultationId: number, newTime: string) {
  return request<string>({
    url: `/teacher/consultation/${consultationId}/adjust-time`,
    method: 'post',
    params: { newTime }
  });
}

/** 取消预约（教师） */
export function cancelTeacherAppointment(consultationId: number) {
  return request<string>({
    url: `/teacher/consultation/${consultationId}/cancel`,
    method: 'post'
  });
}

/** 完成咨询并记录 */
export function completeConsultation(data: Api.Consultation.ConsultationRecordRequest) {
  return request<string>({
    url: '/teacher/consultation/complete',
    method: 'post',
    data
  });
}

/** 获取咨询统计 */
export function fetchConsultationStats() {
  return request<Api.Consultation.ConsultationStats>({
    url: '/teacher/consultation/stats',
    method: 'get'
  });
}
