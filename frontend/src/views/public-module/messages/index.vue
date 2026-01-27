<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchMessages, markMessageAsRead, markAllMessagesAsRead, deleteMessage } from '@/service/api';

defineOptions({ name: 'Messages' });

const loading = ref(false);
const activeTab = ref('all');

interface Message {
  id: number;
  type: string;
  title: string;
  content: string;
  time: string;
  isRead: boolean;
}

const messages = ref<Message[]>([]);

const typeMap: Record<string, { label: string; icon: string; color: string }> = {
  assessment: { label: '测评提醒', icon: 'i-carbon-document', color: '#409eff' },
  report: { label: '报告通知', icon: 'i-carbon-chart-bar', color: '#67c23a' },
  appointment: { label: '预约消息', icon: 'i-carbon-calendar', color: '#e6a23c' },
  intervention: { label: '教师指导', icon: 'i-carbon-user-speaker', color: '#f56c6c' },
  activity: { label: '活动通知', icon: 'i-carbon-events', color: '#909399' },
  system: { label: '系统通知', icon: 'i-carbon-information', color: '#909399' }
};

const filteredMessages = computed(() => {
  if (activeTab.value === 'all') {
    return messages.value;
  }
  if (activeTab.value === 'unread') {
    return messages.value.filter(m => !m.isRead);
  }
  return messages.value.filter(m => m.type === activeTab.value);
});

const unreadCount = computed(() => {
  return messages.value.filter(m => !m.isRead).length;
});

async function loadMessages() {
  loading.value = true;
  try {
    const { data, error } = await fetchMessages();
    if (!error && data) {
      messages.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function handleMarkRead(msg: Message) {
  const { error } = await markMessageAsRead(msg.id);
  if (!error) {
    msg.isRead = true;
    ElMessage.success('已标记为已读');
  }
}

async function handleMarkAllRead() {
  const { error } = await markAllMessagesAsRead();
  if (!error) {
    messages.value.forEach(m => m.isRead = true);
    ElMessage.success('全部标记为已读');
  }
}

async function handleDelete(msg: Message) {
  const { error } = await deleteMessage(msg.id);
  if (!error) {
    const index = messages.value.findIndex(m => m.id === msg.id);
    if (index > -1) {
      messages.value.splice(index, 1);
      ElMessage.success('删除成功');
    }
  }
}

function handleViewDetail(msg: Message) {
  if (!msg.isRead) {
    handleMarkRead(msg);
  }
  ElMessage.info(`查看详情：${msg.title}`);
}

onMounted(() => {
  loadMessages();
});
</script>

<template>
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">消息通知</h2>
      <p class="page-desc">查看系统通知、测评提醒和教师指导消息</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane name="all">
              <template #label>
                全部消息
                <ElBadge v-if="unreadCount > 0" :value="unreadCount" class="ml-2" />
              </template>
            </ElTabPane>
            <ElTabPane label="未读消息" name="unread" />
            <ElTabPane label="测评提醒" name="assessment" />
            <ElTabPane label="报告通知" name="report" />
            <ElTabPane label="预约消息" name="appointment" />
            <ElTabPane label="教师指导" name="intervention" />
            <ElTabPane label="活动通知" name="activity" />
          </ElTabs>
          <ElButton v-if="unreadCount > 0" type="primary" @click="handleMarkAllRead">
            全部标记已读
          </ElButton>
        </div>
      </template>
      
      <div v-if="filteredMessages.length > 0" class="messages-list">
        <div 
          v-for="msg in filteredMessages" 
          :key="msg.id" 
          class="message-item"
          :class="{ unread: !msg.isRead }"
        >
          <div class="message-icon" :style="{ background: typeMap[msg.type]?.color || '#909399' }">
            <i :class="typeMap[msg.type]?.icon || 'i-carbon-information'" />
          </div>
          <div class="message-content">
            <div class="message-header">
              <div class="flex items-center gap-2">
                <span class="message-title">{{ msg.title }}</span>
                <ElTag v-if="!msg.isRead" type="danger" size="small">未读</ElTag>
              </div>
              <span class="message-time">{{ msg.time }}</span>
            </div>
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-actions">
              <ElButton v-if="!msg.isRead" type="primary" link size="small" @click="handleMarkRead(msg)">
                标记已读
              </ElButton>
              <ElButton type="primary" link size="small" @click="handleViewDetail(msg)">
                查看详情
              </ElButton>
              <ElButton type="danger" link size="small" @click="handleDelete(msg)">
                删除
              </ElButton>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else class="py-8">
        <ElEmpty description="暂无消息" />
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.messages-list { display: flex; flex-direction: column; gap: 12px; }
.message-item { display: flex; gap: 16px; padding: 16px; background: #fff; border: 1px solid #eee; border-radius: 8px; transition: all 0.3s; }
.message-item:hover { box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1); }
.message-item.unread { background: #f0f9ff; border-color: #409eff; }
.message-icon { width: 48px; height: 48px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: white; font-size: 24px; flex-shrink: 0; }
.message-content { flex: 1; }
.message-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.message-title { font-size: 16px; font-weight: 600; }
.message-time { font-size: 13px; color: #999; }
.message-text { font-size: 14px; color: #666; line-height: 1.6; margin-bottom: 12px; }
.message-actions { display: flex; gap: 16px; }
</style>
