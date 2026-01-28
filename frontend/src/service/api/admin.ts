import { request } from '../request';

// ==================== 用户管理 ====================

/** 获取用户列表 */
export function fetchUserList(params?: Api.Admin.UserSearchParams) {
  return request<Api.Admin.UserListResponse>({
    url: '/admin/users',
    method: 'get',
    params
  });
}

/** 获取用户详情 */
export function fetchUserDetail(userId: number) {
  return request<Api.Admin.UserVO>({
    url: `/admin/users/${userId}`,
    method: 'get'
  });
}

/** 重置用户密码 */
export function resetUserPassword(userId: number) {
  return request<string>({
    url: `/admin/users/${userId}/reset-password`,
    method: 'post'
  });
}

/** 启用用户 */
export function enableUser(userId: number) {
  return request<string>({
    url: `/admin/users/${userId}/enable`,
    method: 'post'
  });
}

/** 禁用用户 */
export function disableUser(userId: number) {
  return request<string>({
    url: `/admin/users/${userId}/disable`,
    method: 'post'
  });
}

/** 导出用户数据 */
export function exportUsers(params?: Api.Admin.UserSearchParams) {
  return request<Api.Admin.UserVO[]>({
    url: '/admin/users/export',
    method: 'get',
    params
  });
}

/** 创建用户 */
export function createUser(data: {
  username: string;
  password: string;
  realName: string;
  userType: string;
  phone?: string;
  email?: string;
  studentNo?: string;
  grade?: string;
  college?: string;
  major?: string;
  className?: string;
  teacherNo?: string;
  title?: string;
  department?: string;
  isCounselor?: boolean;
}) {
  return request<Api.Admin.UserVO>({
    url: '/admin/users',
    method: 'post',
    data
  });
}

/** 统计用户数量 */
export function countUsers(userType?: string) {
  return request<number>({
    url: '/admin/users/count',
    method: 'get',
    params: { userType }
  });
}

/** 删除用户 */
export function deleteUser(userId: number) {
  return request<string>({
    url: `/admin/users/${userId}`,
    method: 'delete'
  });
}

// ==================== 量表管理 ====================

/** 获取量表列表 */
export function fetchScaleList(params?: Api.Admin.ScaleSearchParams) {
  return request<Api.Admin.ScaleListResponse>({
    url: '/admin/scales',
    method: 'get',
    params
  });
}

/** 获取量表详情 */
export function fetchScaleDetail(scaleId: number) {
  return request<Api.Admin.ScaleVO>({
    url: `/admin/scales/${scaleId}`,
    method: 'get'
  });
}

/** 创建量表 */
export function createScale(data: Api.Admin.ScaleRequest) {
  return request<number>({
    url: '/admin/scales',
    method: 'post',
    data
  });
}

/** 更新量表 */
export function updateScale(scaleId: number, data: Api.Admin.ScaleRequest) {
  return request<string>({
    url: `/admin/scales/${scaleId}`,
    method: 'put',
    data
  });
}

/** 删除量表 */
export function deleteScale(scaleId: number) {
  return request<string>({
    url: `/admin/scales/${scaleId}`,
    method: 'delete'
  });
}

/** 设置量表是否对学生开放 */
export function setScalePublic(scaleId: number, isPublic: boolean) {
  return request<string>({
    url: `/admin/scales/${scaleId}/public`,
    method: 'put',
    params: { isPublic }
  });
}

/** 设置量表启用状态 */
export function setScaleActive(scaleId: number, isActive: boolean) {
  return request<string>({
    url: `/admin/scales/${scaleId}/active`,
    method: 'put',
    params: { isActive }
  });
}

// ==================== 测评管理 ====================

/** 获取测评统计数据 */
export function fetchAssessmentStats() {
  return request<Api.Admin.AssessmentStatsVO>({
    url: '/admin/assessments/stats',
    method: 'get'
  });
}

/** 获取指定年级的风险分布 */
export function fetchGradeRiskDistribution(grade: string) {
  return request<Api.Admin.GradeStatsVO>({
    url: `/admin/assessments/stats/grade/${grade}`,
    method: 'get'
  });
}

/** 处理测评数据异常 */
export function handleAbnormalAssessment(assessmentId: number, reason: string) {
  return request<string>({
    url: `/admin/assessments/${assessmentId}/abnormal`,
    method: 'post',
    params: { reason }
  });
}

// ==================== 系统管理 ====================

/** 获取所有系统配置 */
export function fetchSystemConfigs() {
  return request<Api.Admin.SystemConfig[]>({
    url: '/admin/system/configs',
    method: 'get'
  });
}

/** 保存配置 */
export function saveSystemConfig(data: Api.Admin.SystemConfigRequest) {
  return request<string>({
    url: '/admin/system/configs',
    method: 'post',
    data
  });
}

/** 批量保存配置 */
export function saveSystemConfigs(data: Api.Admin.SystemConfigRequest[]) {
  return request<string>({
    url: '/admin/system/configs/batch',
    method: 'post',
    data
  });
}

/** 删除配置 */
export function deleteSystemConfig(configKey: string) {
  return request<string>({
    url: `/admin/system/configs/${configKey}`,
    method: 'delete'
  });
}

/** 获取系统监控信息 */
export function fetchSystemMonitor() {
  return request<Api.Admin.SystemMonitor>({
    url: '/admin/system/monitor',
    method: 'get'
  });
}

// ==================== 数据管理 ====================

/** 获取全校心理健康整体状况 */
export function fetchOverallStatus() {
  return request<Api.Admin.OverallStatus>({
    url: '/admin/data/overview',
    method: 'get'
  });
}

/** 获取各年级风险分布 */
export function fetchRiskByGrade() {
  return request<Api.Admin.GradeRiskDistribution>({
    url: '/admin/data/risk/grade',
    method: 'get'
  });
}

/** 获取各专业风险分布 */
export function fetchRiskByMajor() {
  return request<Api.Admin.MajorRiskDistribution>({
    url: '/admin/data/risk/major',
    method: 'get'
  });
}

/** 获取年度变化趋势 */
export function fetchYearlyTrend(year?: number) {
  const url = year ? `/admin/data/trend/${year}` : '/admin/data/trend';
  return request<Api.Admin.YearlyTrend>({
    url,
    method: 'get'
  });
}

/** 生成全校心理健康分析报告 */
export function generateSchoolReport() {
  return request<Api.Admin.SchoolReport>({
    url: '/admin/data/report',
    method: 'get'
  });
}

/** 备份数据库 */
export function backupDatabase() {
  return request<string>({
    url: '/admin/data/backup',
    method: 'post'
  });
}

/** 恢复数据库 */
export function restoreDatabase(backupFile: string) {
  return request<string>({
    url: '/admin/data/restore',
    method: 'post',
    params: { backupFile }
  });
}

/** 发布系统公告（广播给所有用户） */
export function broadcastAnnouncement(data: { title: string; content: string; targetRole?: string }) {
  return request<{ sentCount: number }>({
    url: '/admin/system/broadcast',
    method: 'post',
    data
  });
}
