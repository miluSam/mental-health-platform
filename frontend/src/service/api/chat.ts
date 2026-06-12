import { request } from '../request';

/** 获取会话列表 */
export function fetchConversations() {
  return request<Api.Chat.ConversationVO[]>({
    url: '/chat/conversations',
    method: 'get'
  });
}

/** 获取聊天记录 */
export function fetchChatHistory(partnerId: number, page = 1, size = 50) {
  return request<Api.Chat.ChatMessageVO[]>({
    url: `/chat/history/${partnerId}`,
    method: 'get',
    params: { page, size }
  });
}

/** 发送消息 */
export function sendChatMessage(data: Api.Chat.ChatSendRequest) {
  return request<Api.Chat.ChatMessageVO>({
    url: '/chat/send',
    method: 'post',
    data
  });
}

/** 标记消息为已读 */
export function markChatAsRead(partnerId: number) {
  return request<void>({
    url: `/chat/read/${partnerId}`,
    method: 'post'
  });
}

/** 获取未读消息数 */
export function fetchChatUnreadCount() {
  return request<{ count: number }>({
    url: '/chat/unread-count',
    method: 'get'
  });
}

/** 搜索可私聊的用户 */
export function searchChatUsers(keyword: string) {
  return request<Api.Chat.ConversationVO[]>({
    url: '/chat/search-users',
    method: 'get',
    params: { keyword }
  });
}
