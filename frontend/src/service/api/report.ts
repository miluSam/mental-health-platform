import { request } from '../request';

/**
 * 学生报告API
 */

/** 获取报告列表 */
export function fetchReportList(riskLevel?: string) {
  return request<Api.Report.ReportDetail[]>({
    url: '/student/report/list',
    method: 'get',
    params: { riskLevel }
  });
}

/** 获取报告详情 */
export function fetchReportDetail(assessmentId: number) {
  return request<Api.Report.ReportDetail>({
    url: `/student/report/${assessmentId}`,
    method: 'get'
  });
}

/** 重新生成报告 */
export function regenerateReport(assessmentId: number) {
  return request<Api.Report.ReportDetail>({
    url: `/student/report/${assessmentId}/regenerate`,
    method: 'post'
  });
}
