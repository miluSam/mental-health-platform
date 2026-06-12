import { request } from '../request';

/**
 * 用户反馈API
 */

/** 提交反馈 */
export function submitFeedback(data: Api.Feedback.FeedbackRequest) {
  return request<Api.Feedback.FeedbackVO>({
    url: '/user/feedback',
    method: 'post',
    data
  });
}

/** 获取我的反馈列表 */
export function fetchMyFeedbacks() {
  return request<Api.Feedback.FeedbackVO[]>({
    url: '/user/feedback/list',
    method: 'get'
  });
}

/** 删除反馈 */
export function deleteFeedback(id: number) {
  return request<void>({
    url: `/user/feedback/${id}`,
    method: 'delete'
  });
}

/** 获取量表评价列表 */
export function fetchScaleEvaluations(scaleId: number) {
  return request<Api.Feedback.FeedbackVO[]>({
    url: `/user/feedback/scale/${scaleId}/evaluations`,
    method: 'get'
  });
}

/** 获取量表平均评分 */
export function fetchScaleRating(scaleId: number) {
  return request<{ rating: number }>({
    url: `/user/feedback/scale/${scaleId}/rating`,
    method: 'get'
  });
}

/**
 * 反馈管理API（管理员）
 */

/** 获取所有反馈列表 */
export function fetchAllFeedbacks(params: {
  feedbackType?: string;
  status?: string;
  page?: number;
  size?: number;
}) {
  return request<Api.Common.PageResult<Api.Feedback.FeedbackVO>>({
    url: '/admin/feedback/list',
    method: 'get',
    params
  });
}

/** 获取反馈详情 */
export function fetchFeedbackDetail(id: number) {
  return request<Api.Feedback.FeedbackVO>({
    url: `/admin/feedback/${id}`,
    method: 'get'
  });
}

/** 回复反馈 */
export function replyFeedback(id: number, reply: string) {
  return request<void>({
    url: `/admin/feedback/${id}/reply`,
    method: 'post',
    data: { reply }
  });
}

/** 更新反馈状态 */
export function updateFeedbackStatus(id: number, status: string) {
  return request<void>({
    url: `/admin/feedback/${id}/status`,
    method: 'post',
    params: { status }
  });
}
