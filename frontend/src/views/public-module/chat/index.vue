<script setup lang="ts">
import { ref, computed, onMounted, nextTick, onUnmounted } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { fetchConversations, fetchChatHistory, sendChatMessage, markChatAsRead, searchChatUsers } from '@/service/api';
import { useAuthStore } from '@/store/modules/auth';
import { useChatStore } from '@/store/modules/chat';
import { localStg } from '@/utils/storage';
import { Client } from '@stomp/stompjs';

defineOptions({ name: 'ChatPage' });

const route = useRoute();
const authStore = useAuthStore();
const chatStore = useChatStore();
const loading = ref(false);
const conversations = ref<Api.Chat.ConversationVO[]>([]);
const currentPartner = ref<Api.Chat.ConversationVO | null>(null);
const messages = ref<Api.Chat.ChatMessageVO[]>([]);
const newMessage = ref('');
const messageListRef = ref<HTMLElement | null>(null);
const wsConnected = ref(false);

// 当前用户ID
const currentUserId = computed(() => authStore.userInfo.id);

// 新建会话相关
const showNewChatDialog = ref(false);
const searchKeyword = ref('');
const searchResults = ref<Api.Chat.ConversationVO[]>([]);
const searching = ref(false);

let stompClient: Client | null = null;
let searchTimer: ReturnType<typeof setTimeout> | null = null;

// 判断消息是否是自己发的
function isMyMessage(msg: Api.Chat.ChatMessageVO): boolean {
  return msg.senderId === currentUserId.value;
}

// 加载会话列表
async function loadConversations() {
  loading.value = true;
  try {
    const { data, error } = await fetchConversations();
    if (!error && data) {
      conversations.value = data;
    }
  } finally {
    loading.value = false;
  }
}

// 从URL参数打开指定用户的会话
async function openChatFromParams() {
  const userId = route.query.userId;
  const userName = route.query.userName as string;
  
  if (userId) {
    const targetId = Number(userId);
    // 先检查是否已有会话
    const existing = conversations.value.find(c => c.id === targetId);
    if (existing) {
      selectConversation(existing);
    } else if (userName) {
      // 创建新会话
      const newConv: Api.Chat.ConversationVO = {
        id: targetId,
        name: userName,
        userType: 'STUDENT',
        lastMessage: '',
        unreadCount: 0
      };
      conversations.value.unshift(newConv);
      selectConversation(newConv);
    }
  }
}

// 选择会话
async function selectConversation(conv: Api.Chat.ConversationVO) {
  currentPartner.value = conv;
  await loadChatHistory();
  await markChatAsRead(conv.id);
  // 更新全局未读数
  if (conv.unreadCount && conv.unreadCount > 0) {
    chatStore.decrementUnread(conv.unreadCount);
  }
  conv.unreadCount = 0;
}

// 加载聊天记录
async function loadChatHistory() {
  if (!currentPartner.value) return;
  
  loading.value = true;
  try {
    const { data, error } = await fetchChatHistory(currentPartner.value.id);
    if (!error && data) {
      messages.value = data;
      scrollToBottom();
    }
  } finally {
    loading.value = false;
  }
}

// 发送消息
async function handleSend() {
  if (!newMessage.value.trim() || !currentPartner.value) return;
  
  const content = newMessage.value.trim();
  newMessage.value = '';
  
  try {
    const { data, error } = await sendChatMessage({
      receiverId: currentPartner.value.id,
      content,
      messageType: 'TEXT'
    });
    
    if (!error && data) {
      messages.value.push(data);
      scrollToBottom();
      
      // 更新会话列表
      const conv = conversations.value.find(c => c.id === currentPartner.value?.id);
      if (conv) {
        conv.lastMessage = content;
        conv.lastTime = data.createdTime;
      } else {
        // 新会话，添加到列表
        loadConversations();
      }
    }
  } catch (e) {
    ElMessage.error('发送失败');
  }
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight;
    }
  });
}

// 格式化时间
function formatTime(dateStr: string) {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  const now = new Date();
  const isToday = date.toDateString() === now.toDateString();
  
  if (isToday) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  }
  return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
}

// 搜索用户（防抖）
function handleSearchInput() {
  if (searchTimer) {
    clearTimeout(searchTimer);
  }
  searchTimer = setTimeout(() => {
    doSearch();
  }, 300);
}

// 执行搜索
async function doSearch() {
  if (!searchKeyword.value.trim()) {
    searchResults.value = [];
    return;
  }
  
  searching.value = true;
  try {
    const { data, error } = await searchChatUsers(searchKeyword.value.trim());
    if (!error && data) {
      searchResults.value = data;
    }
  } finally {
    searching.value = false;
  }
}

// 选择搜索结果，开始新会话
function selectSearchResult(user: Api.Chat.ConversationVO) {
  // 检查是否已有会话
  const existing = conversations.value.find(c => c.id === user.id);
  if (existing) {
    selectConversation(existing);
  } else {
    // 创建新会话
    currentPartner.value = user;
    messages.value = [];
    // 添加到会话列表
    conversations.value.unshift(user);
  }
  showNewChatDialog.value = false;
  searchKeyword.value = '';
  searchResults.value = [];
}

// 打开新建会话弹窗
function openNewChatDialog() {
  showNewChatDialog.value = true;
  searchKeyword.value = '';
  searchResults.value = [];
}

// 初始化WebSocket连接
function initWebSocket() {
  const token = localStg.get('token');
  if (!token) {
    console.warn('No token, WebSocket disabled');
    // 没有WebSocket时使用轮询
    startPolling();
    return;
  }
  
  try {
    const wsUrl = import.meta.env.DEV 
      ? 'ws://localhost:8080/api/ws' 
      : `${window.location.protocol === 'https:' ? 'wss:' : 'ws:'}//${window.location.host}/api/ws`;
    
    stompClient = new Client({
      brokerURL: wsUrl,
      connectHeaders: {
        Authorization: `Bearer ${token}`
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      debug: (str) => {
        console.log('STOMP:', str);
      },
      onConnect: () => {
        console.log('WebSocket connected successfully');
        wsConnected.value = true;
        stopPolling();
        
        // 订阅个人消息队列
        stompClient?.subscribe('/user/queue/chat', (message) => {
          console.log('Received message:', message.body);
          const chatMessage = JSON.parse(message.body) as Api.Chat.ChatMessageVO;
          handleIncomingMessage(chatMessage);
        });
      },
      onStompError: (frame) => {
        console.warn('WebSocket STOMP error:', frame.headers['message']);
        wsConnected.value = false;
        startPolling();
      },
      onWebSocketError: (event) => {
        console.warn('WebSocket error:', event);
        wsConnected.value = false;
        startPolling();
      },
      onDisconnect: () => {
        console.log('WebSocket disconnected');
        wsConnected.value = false;
        startPolling();
      }
    });
    
    stompClient.activate();
  } catch (e) {
    console.warn('WebSocket not available:', e);
    wsConnected.value = false;
    startPolling();
  }
}

// 处理收到的消息
function handleIncomingMessage(chatMessage: Api.Chat.ChatMessageVO) {
  if (currentPartner.value && chatMessage.senderId === currentPartner.value.id) {
    // 当前正在和发送者聊天，直接显示消息
    messages.value.push(chatMessage);
    scrollToBottom();
    markChatAsRead(chatMessage.senderId);
  } else {
    // 不是当前聊天对象，更新会话列表和全局未读数
    const conv = conversations.value.find(c => c.id === chatMessage.senderId);
    if (conv) {
      conv.unreadCount = (conv.unreadCount || 0) + 1;
      conv.lastMessage = chatMessage.content;
      conv.lastTime = chatMessage.createdTime;
    } else {
      loadConversations();
    }
    // 更新全局未读数
    chatStore.incrementUnread();
  }
}

// 轮询作为WebSocket的备用方案
let pollingTimer: ReturnType<typeof setInterval> | null = null;
let lastMessageTime: string | null = null;

function startPolling() {
  if (pollingTimer) return;
  console.log('Starting polling fallback');
  pollingTimer = setInterval(async () => {
    if (currentPartner.value) {
      await loadChatHistory();
    }
    await loadConversations();
  }, 5000); // 每5秒轮询一次
}

function stopPolling() {
  if (pollingTimer) {
    clearInterval(pollingTimer);
    pollingTimer = null;
    console.log('Stopped polling');
  }
}

onMounted(async () => {
  await loadConversations();
  await openChatFromParams();
  initWebSocket();
});

onUnmounted(() => {
  if (stompClient) {
    stompClient.deactivate();
  }
  if (searchTimer) {
    clearTimeout(searchTimer);
  }
  stopPolling();
});
</script>

<template>
  <div class="chat-container">
    <!-- 会话列表 -->
    <div class="conversation-list">
      <div class="list-header">
        <h3>消息</h3>
        <div class="header-actions">
          <span v-if="wsConnected" class="ws-status connected">实时</span>
          <span v-else class="ws-status">离线</span>
          <ElButton type="primary" size="small" @click="openNewChatDialog">
            <i class="i-carbon-add mr-1" />发起私聊
          </ElButton>
        </div>
      </div>
      <div class="list-content" v-loading="loading && !currentPartner">
        <div 
          v-for="conv in conversations" 
          :key="conv.id"
          class="conversation-item"
          :class="{ active: currentPartner?.id === conv.id }"
          @click="selectConversation(conv)"
        >
          <div class="avatar">
            <ElAvatar :size="48">{{ conv.name?.charAt(0) }}</ElAvatar>
            <span v-if="conv.unreadCount" class="unread-badge">{{ conv.unreadCount > 99 ? '99+' : conv.unreadCount }}</span>
          </div>
          <div class="conv-info">
            <div class="conv-header">
              <span class="conv-name">{{ conv.name }}</span>
              <span class="conv-time">{{ formatTime(conv.lastTime) }}</span>
            </div>
            <div class="conv-preview">
              <div class="conv-tags-row">
                <ElTag size="small" :type="conv.userType === 'TEACHER' ? 'success' : 'info'">
                  {{ conv.userType === 'TEACHER' ? '教师' : '学生' }}
                </ElTag>
                <ElTooltip
                  v-if="conv.certifications?.length"
                  :content="conv.certifications.join('、')"
                  placement="top"
                  :disabled="conv.certifications.length <= 1 && conv.certifications[0]?.length <= 8"
                >
                  <span class="cert-tags-inline">
                    <ElTag v-for="cert in conv.certifications.slice(0, 2)" :key="cert" size="small" type="warning">
                      {{ cert.length > 8 ? cert.substring(0, 8) + '...' : cert }}
                    </ElTag>
                    <span v-if="conv.certifications.length > 2" class="more-certs">+{{ conv.certifications.length - 2 }}</span>
                  </span>
                </ElTooltip>
              </div>
              <span class="preview-text">{{ conv.lastMessage }}</span>
            </div>
          </div>
        </div>
        <div v-if="conversations.length === 0" class="empty-list">
          <ElEmpty description="暂无消息">
            <ElButton type="primary" @click="openNewChatDialog">发起私聊</ElButton>
          </ElEmpty>
        </div>
      </div>
    </div>
    
    <!-- 聊天区域 -->
    <div class="chat-area">
      <template v-if="currentPartner">
        <div class="chat-header">
          <span class="partner-name">{{ currentPartner.name }}</span>
          <div class="header-tags-row">
            <ElTag size="small" :type="currentPartner.userType === 'TEACHER' ? 'success' : 'info'">
              {{ currentPartner.userType === 'TEACHER' ? '教师' : '学生' }}
            </ElTag>
            <ElTooltip
              v-if="currentPartner.certifications?.length"
              :content="currentPartner.certifications.join('、')"
              placement="bottom"
              :disabled="currentPartner.certifications.length <= 2"
            >
              <span class="cert-tags-inline">
                <ElTag v-for="cert in currentPartner.certifications.slice(0, 3)" :key="cert" size="small" type="warning">
                  {{ cert }}
                </ElTag>
                <span v-if="currentPartner.certifications.length > 3" class="more-certs">+{{ currentPartner.certifications.length - 3 }}</span>
              </span>
            </ElTooltip>
          </div>
        </div>
        
        <div class="message-list" ref="messageListRef" v-loading="loading">
          <div v-if="messages.length === 0" class="empty-messages">
            <p>暂无消息，发送第一条消息开始聊天吧</p>
          </div>
          <div 
            v-for="msg in messages" 
            :key="msg.id"
            class="message-item"
            :class="{ mine: isMyMessage(msg) }"
          >
            <!-- 对方消息：头像 + 内容 -->
            <template v-if="!isMyMessage(msg)">
              <ElAvatar :size="36">{{ currentPartner?.name?.charAt(0) }}</ElAvatar>
              <div class="message-content">
                <div class="message-bubble">{{ msg.content }}</div>
                <div class="message-time">{{ formatTime(msg.createdTime) }}</div>
              </div>
            </template>
            <!-- 自己消息：内容 + 头像 -->
            <template v-else>
              <div class="message-content">
                <div class="message-bubble">{{ msg.content }}</div>
                <div class="message-time">{{ formatTime(msg.createdTime) }}</div>
              </div>
              <ElAvatar :size="36">{{ authStore.userInfo.realName?.charAt(0) }}</ElAvatar>
            </template>
          </div>
        </div>
        
        <div class="chat-input">
          <ElInput 
            v-model="newMessage" 
            type="textarea" 
            :rows="3" 
            placeholder="输入消息..."
            @keyup.ctrl.enter="handleSend"
          />
          <div class="input-actions">
            <span class="hint">Ctrl + Enter 发送</span>
            <ElButton type="primary" @click="handleSend" :disabled="!newMessage.trim()">
              发送
            </ElButton>
          </div>
        </div>
      </template>
      
      <div v-else class="no-chat-selected">
        <ElEmpty description="选择一个会话开始聊天">
          <ElButton type="primary" @click="openNewChatDialog">发起私聊</ElButton>
        </ElEmpty>
      </div>
    </div>
    
    <!-- 新建会话弹窗 -->
    <ElDialog v-model="showNewChatDialog" title="发起私聊" width="450px">
      <div class="search-box">
        <ElInput 
          v-model="searchKeyword" 
          placeholder="搜索用户姓名或用户名..."
          clearable
          @input="handleSearchInput"
          @clear="searchResults = []"
        >
          <template #prefix><i class="i-carbon-search" /></template>
        </ElInput>
      </div>
      
      <div class="search-results" v-loading="searching">
        <div v-if="searchResults.length === 0 && searchKeyword && !searching" class="no-results">
          <ElEmpty description="未找到用户" :image-size="60" />
        </div>
        <div v-else-if="searchResults.length === 0 && !searchKeyword" class="search-hint">
          <p>输入姓名或用户名搜索</p>
          <p class="hint-sub">学生可搜索教师，教师可搜索学生</p>
        </div>
        <div 
          v-for="user in searchResults" 
          :key="user.id"
          class="search-result-item"
          @click="selectSearchResult(user)"
        >
          <ElAvatar :size="40">{{ user.name?.charAt(0) }}</ElAvatar>
          <div class="user-info">
            <span class="user-name">{{ user.name }}</span>
            <div class="user-tags-row">
              <ElTag size="small" :type="user.userType === 'TEACHER' ? 'success' : 'info'">
                {{ user.userType === 'TEACHER' ? '教师' : '学生' }}
              </ElTag>
              <ElTooltip
                v-if="user.certifications?.length"
                :content="user.certifications.join('、')"
                placement="top"
                :disabled="user.certifications.length <= 2"
              >
                <span class="cert-tags-inline">
                  <ElTag v-for="cert in user.certifications.slice(0, 2)" :key="cert" size="small" type="warning">
                    {{ cert.length > 8 ? cert.substring(0, 8) + '...' : cert }}
                  </ElTag>
                  <span v-if="user.certifications.length > 2" class="more-certs">+{{ user.certifications.length - 2 }}</span>
                </span>
              </ElTooltip>
            </div>
          </div>
        </div>
      </div>
    </ElDialog>
  </div>
</template>

<style scoped>
.chat-container {
  display: flex;
  height: calc(100vh - 120px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.conversation-list {
  width: 320px;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.list-header {
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.list-header h3 {
  margin: 0;
  font-size: 18px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ws-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  background: #909399;
  color: #fff;
}

.ws-status.connected {
  background: #67c23a;
}

.list-content {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.conversation-item:hover {
  background: #f5f7fa;
}

.conversation-item.active {
  background: #ecf5ff;
}

.avatar {
  position: relative;
  margin-right: 12px;
}

.unread-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  background: #f56c6c;
  color: #fff;
  font-size: 12px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.conv-name {
  font-weight: 500;
  font-size: 15px;
}

.conv-time {
  font-size: 12px;
  color: #909399;
}

.conv-preview {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.conv-tags-row {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: nowrap;
  overflow: hidden;
}

.preview-text {
  font-size: 13px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  gap: 8px;
}

.partner-name {
  font-size: 16px;
  font-weight: 500;
}

.message-list {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f5f7fa;
}

.empty-messages {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.message-item {
  display: flex;
  margin-bottom: 16px;
  gap: 8px;
  align-items: flex-start;
}

.message-item.mine {
  justify-content: flex-end;
}

.message-content {
  max-width: 60%;
}

.message-bubble {
  padding: 10px 14px;
  background: #fff;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.message-item.mine .message-bubble {
  background: #409eff;
  color: #fff;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.message-item.mine .message-time {
  text-align: right;
}

.chat-input {
  padding: 16px;
  border-top: 1px solid #e4e7ed;
  background: #fff;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.hint {
  font-size: 12px;
  color: #909399;
}

.no-chat-selected {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-list {
  padding: 40px 20px;
}

/* 搜索弹窗样式 */
.search-box {
  margin-bottom: 16px;
}

.search-results {
  min-height: 200px;
  max-height: 350px;
  overflow-y: auto;
}

.no-results, .search-hint {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: #909399;
}

.hint-sub {
  font-size: 12px;
  margin-top: 4px;
}

.search-result-item {
  display: flex;
  align-items: center;
  padding: 12px;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.2s;
}

.search-result-item:hover {
  background: #f5f7fa;
}

.user-info {
  margin-left: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-weight: 500;
}

.user-tags-row {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: nowrap;
}

.cert-tags-inline {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  flex-wrap: nowrap;
}

.more-certs {
  font-size: 12px;
  color: #e6a23c;
  font-weight: 500;
}

.header-tags-row {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
}
</style>
