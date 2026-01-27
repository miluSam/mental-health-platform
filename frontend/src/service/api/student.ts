import { request } from '../request';

/**
 * 学生测评API
 */

/** 获取可用量表列表 */
export function fetchAvailableScales() {
  return request<Api.Student.ScaleDetail[]>({
    url: '/student/assessment/scales',
    method: 'get'
  });
}

/** 获取量表列表（公共） */
export function fetchPublicScaleList(category?: string) {
  return request<Api.Student.Scale[]>({
    url: '/student/assessment/scales',
    method: 'get',
    params: { category }
  });
}

/** 获取学生量表详情 */
export function fetchStudentScaleDetail(scaleId: number) {
  return request<Api.Student.ScaleDetail>({
    url: `/student/assessment/scales/${scaleId}`,
    method: 'get'
  });
}

/** 开始测评 */
export function startAssessment(data: Api.Student.StartAssessmentRequest) {
  return request<Api.Student.AssessmentDetail>({
    url: '/student/assessment/start',
    method: 'post',
    data
  });
}

/** 获取测评详情 */
export function fetchAssessmentDetail(assessmentId: number) {
  return request<Api.Student.AssessmentDetail>({
    url: `/student/assessment/${assessmentId}`,
    method: 'get'
  });
}

/** 保存答案 */
export function saveAssessmentAnswers(data: Api.Student.SubmitAnswerRequest) {
  return request<null>({
    url: '/student/assessment/save',
    method: 'post',
    data
  });
}

/** 提交测评 */
export function submitAssessment(assessmentId: number) {
  return request<Api.Student.AssessmentDetail>({
    url: `/student/assessment/${assessmentId}/submit`,
    method: 'post'
  });
}

/** 获取进行中的测评列表 */
export function fetchInProgressAssessments() {
  return request<Api.Student.AssessmentDetail[]>({
    url: '/student/assessment/in-progress',
    method: 'get'
  });
}

/** 获取已完成的测评列表 */
export function fetchCompletedAssessments() {
  return request<Api.Student.AssessmentDetail[]>({
    url: '/student/assessment/completed',
    method: 'get'
  });
}
