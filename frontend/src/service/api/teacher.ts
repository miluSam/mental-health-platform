import { request } from '../request';

/**
 * 教师学生管理API
 */

/** 获取学生列表 */
export function fetchStudentList(params: {
  keyword?: string;
  grade?: string;
  className?: string;
  riskLevel?: string;
  page?: number;
  size?: number;
}) {
  return request<Api.Common.PageResult<Api.Teacher.StudentInfo>>({
    url: '/teacher/students/list',
    method: 'get',
    params
  });
}

/** 获取学生详情 */
export function fetchStudentDetail(studentId: number) {
  return request<Api.Teacher.StudentInfo>({
    url: `/teacher/students/${studentId}`,
    method: 'get'
  });
}

/** 获取学生测评历史 */
export function fetchStudentAssessments(studentId: number) {
  return request<Api.User.AssessmentHistory[]>({
    url: `/teacher/students/${studentId}/assessments`,
    method: 'get'
  });
}

/** 添加重点关注 */
export function addFocusStudent(data: Api.Teacher.FocusStudentRequest) {
  return request<string>({
    url: '/teacher/students/focus',
    method: 'post',
    data
  });
}

/** 取消重点关注 */
export function removeFocusStudent(focusId: number) {
  return request<string>({
    url: `/teacher/students/focus/${focusId}`,
    method: 'delete'
  });
}

/** 获取重点关注学生列表 */
export function fetchFocusStudents(status?: string) {
  return request<Api.Teacher.FocusStudent[]>({
    url: '/teacher/students/focus/list',
    method: 'get',
    params: { status }
  });
}

/** 获取重点关注学生详情 */
export function fetchFocusStudentDetail(focusId: number) {
  return request<Api.Teacher.FocusStudent>({
    url: `/teacher/students/focus/${focusId}`,
    method: 'get'
  });
}

/** 添加跟进记录 */
export function addFollowUpRecord(data: Api.Teacher.FollowUpRequest) {
  return request<string>({
    url: '/teacher/students/focus/follow-up',
    method: 'post',
    data
  });
}

/** 更新干预状态 */
export function updateInterventionStatus(focusId: number, status: string) {
  return request<string>({
    url: `/teacher/students/focus/${focusId}/status`,
    method: 'put',
    params: { status }
  });
}

/** 向学生发送消息 */
export function sendMessageToStudent(studentId: number, data: { title: string; content: string }) {
  return request<string>({
    url: `/teacher/students/${studentId}/message`,
    method: 'post',
    data
  });
}

/**
 * 教师测评管理API
 */

/** 获取待审核测评列表 */
export function fetchPendingAssessments(page?: number, size?: number) {
  return request<Api.Common.PageResult<Api.Student.AssessmentDetail>>({
    url: '/teacher/assessments/pending',
    method: 'get',
    params: { page, size }
  });
}

/** 审核测评数据 */
export function validateAssessment(assessmentId: number, isValid: boolean, reason?: string) {
  return request<string>({
    url: `/teacher/assessments/${assessmentId}/validate`,
    method: 'post',
    params: { isValid, reason }
  });
}

/** 创建团体测评任务 */
export function createGroupTask(data: Api.Teacher.GroupTaskRequest) {
  return request<Api.Teacher.GroupTask>({
    url: '/teacher/assessments/group-task',
    method: 'post',
    data
  });
}

/** 获取团体测评任务列表 */
export function fetchGroupTasks(status?: string) {
  return request<Api.Teacher.GroupTask[]>({
    url: '/teacher/assessments/group-tasks',
    method: 'get',
    params: { status }
  });
}

/** 获取团体测评任务详情 */
export function fetchGroupTaskDetail(taskId: number) {
  return request<Api.Teacher.GroupTask>({
    url: `/teacher/assessments/group-task/${taskId}`,
    method: 'get'
  });
}

/** 发布团体测评任务 */
export function publishGroupTask(taskId: number) {
  return request<string>({
    url: `/teacher/assessments/group-task/${taskId}/publish`,
    method: 'post'
  });
}

/** 取消团体测评任务 */
export function cancelGroupTask(taskId: number) {
  return request<string>({
    url: `/teacher/assessments/group-task/${taskId}/cancel`,
    method: 'post'
  });
}

/** 获取任务完成进度 */
export function fetchTaskProgress(taskId: number) {
  return request<Api.Teacher.GroupTask>({
    url: `/teacher/assessments/group-task/${taskId}/progress`,
    method: 'get'
  });
}

/** 获取群体统计数据 */
export function fetchGroupStats() {
  return request<Api.Teacher.GroupStats>({
    url: '/teacher/assessments/stats',
    method: 'get'
  });
}
