import { request } from '../request';

/** 获取启用的求助渠道（公共接口） */
export function fetchEnabledHelpContacts() {
  return request<Api.HelpContact.HelpContactVO[]>({
    url: '/help-contacts',
    method: 'get'
  });
}

/** 获取所有求助渠道（管理接口） */
export function fetchAllHelpContacts() {
  return request<Api.HelpContact.HelpContactVO[]>({
    url: '/teacher/help-contacts',
    method: 'get'
  });
}

/** 创建求助渠道 */
export function createHelpContact(data: Api.HelpContact.HelpContactRequest) {
  return request<Api.HelpContact.HelpContactVO>({
    url: '/teacher/help-contacts',
    method: 'post',
    data
  });
}

/** 更新求助渠道 */
export function updateHelpContact(id: number, data: Api.HelpContact.HelpContactRequest) {
  return request<Api.HelpContact.HelpContactVO>({
    url: `/teacher/help-contacts/${id}`,
    method: 'put',
    data
  });
}

/** 删除求助渠道 */
export function deleteHelpContact(id: number) {
  return request<void>({
    url: `/teacher/help-contacts/${id}`,
    method: 'delete'
  });
}

/** 切换启用状态 */
export function toggleHelpContactEnabled(id: number, enabled: boolean) {
  return request<void>({
    url: `/teacher/help-contacts/${id}/toggle`,
    method: 'post',
    params: { enabled }
  });
}
