import { request } from '../request';

/** 获取消息列表 */
export function fetchMessages() {
  return request<Api.Message.MessageVO[]>({
    url: '/messages',
    method: 'get'
  });
}

/** 获取未读消息数量 */
export function fetchUnreadCount() {
  return request<{ count: number }>({
    url: '/messages/unread-count',
    method: 'get'
  });
}

/** 标记消息为已读 */
export function markMessageAsRead(id: number) {
  return request<void>({
    url: `/messages/${id}/read`,
    method: 'post'
  });
}

/** 标记所有消息为已读 */
export function markAllMessagesAsRead() {
  return request<void>({
    url: '/messages/read-all',
    method: 'post'
  });
}

/** 删除消息 */
export function deleteMessage(id: number) {
  return request<void>({
    url: `/messages/${id}`,
    method: 'delete'
  });
}
