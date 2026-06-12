import { request } from '../request';

/**
 * 心理健康资源API
 */

/** 获取已发布资源列表（公共） */
export function fetchPublishedResources(params: {
  resourceType?: string;
  category?: string;
  keyword?: string;
  page?: number;
  size?: number;
}) {
  return request<Api.Common.PageResult<Api.Resource.ResourceVO>>({
    url: '/resources/list',
    method: 'get',
    params
  });
}

/** 获取资源详情（公共） */
export function fetchResourceDetail(id: number) {
  return request<Api.Resource.ResourceVO>({
    url: `/resources/${id}`,
    method: 'get'
  });
}

/** 点赞资源 */
export function likeResource(id: number) {
  return request<{ liked: boolean; message: string }>({
    url: `/resources/${id}/like`,
    method: 'post'
  });
}

/** 取消点赞 */
export function unlikeResource(id: number) {
  return request<{ unliked: boolean; message: string }>({
    url: `/resources/${id}/like`,
    method: 'delete'
  });
}

/** 检查是否已点赞 */
export function checkLiked(id: number) {
  return request<boolean>({
    url: `/resources/${id}/liked`,
    method: 'get'
  });
}

/** 批量检查点赞状态 */
export function fetchLikedResourceIds(resourceIds: number[]) {
  return request<number[]>({
    url: '/resources/liked-ids',
    method: 'post',
    data: resourceIds
  });
}

/**
 * 资源管理API（管理员/教师）
 */

/** 获取所有资源列表 */
export function fetchAllResources(params: {
  resourceType?: string;
  category?: string;
  isPublished?: boolean;
  page?: number;
  size?: number;
}, isTeacher = false) {
  return request<Api.Common.PageResult<Api.Resource.ResourceVO>>({
    url: isTeacher ? '/teacher/resources/list' : '/admin/resources/list',
    method: 'get',
    params
  });
}

/** 创建资源 */
export function createResource(data: Api.Resource.ResourceRequest, isTeacher = false) {
  return request<Api.Resource.ResourceVO>({
    url: isTeacher ? '/teacher/resources' : '/admin/resources',
    method: 'post',
    data
  });
}

/** 更新资源 */
export function updateResource(id: number, data: Api.Resource.ResourceRequest, isTeacher = false) {
  return request<Api.Resource.ResourceVO>({
    url: isTeacher ? `/teacher/resources/${id}` : `/admin/resources/${id}`,
    method: 'put',
    data
  });
}

/** 删除资源 */
export function deleteResource(id: number, isTeacher = false) {
  return request<void>({
    url: isTeacher ? `/teacher/resources/${id}` : `/admin/resources/${id}`,
    method: 'delete'
  });
}

/** 发布/取消发布资源 */
export function publishResource(id: number, publish: boolean, isTeacher = false) {
  return request<void>({
    url: isTeacher ? `/teacher/resources/${id}/publish` : `/admin/resources/${id}/publish`,
    method: 'post',
    params: { publish }
  });
}

/** 设置推荐 */
export function setResourceFeatured(id: number, featured: boolean, isTeacher = false) {
  return request<void>({
    url: isTeacher ? `/teacher/resources/${id}/featured` : `/admin/resources/${id}/featured`,
    method: 'post',
    params: { featured }
  });
}
