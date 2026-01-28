<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { fetchMessages, markMessageAsRead, markAllMessagesAsRead, deleteMessage } from '@/service/api';
import { startAssessment } from '@/service/api/student';
import { useAuthStore } from '@/store/modules/auth';

defineOptions({ name: 'Messages' });

const authStore = useAuthStore();
const isTeacher = computed(() => authStore.userInfo.userType === 'TEACHER');

const router = useRouter();
const loading = ref(false);
const activeTab = ref('all');

interface Message {
  id: number;
  type: string;
  title: string;
  content: string;
  time: string;
  isRead: boolean;
  relatedId?: number;
}

const messages = ref<Message[]>([]);

// 从消息内容中提取截止时间
function extractDeadline(content: string): Date | null {
  const match = content.match(/\[DEADLINE:([^\]]+)\]/);
  if (match && match[1]) {
    try {
      return new Date(match[1]);
    } catch {
      return null;
    }
  }
  return null;
}

// 检查任务是否已取消
function isTaskCancelled(msg: Message): boolean {
  if (msg.type !== 'assessment') return false;
  return msg.content.includes('[CANCELLED]');
}

// 检查测评是否已过期
function isAssessmentExpired(msg: Message): boolean {
  if (msg.type !== 'assessment') return false;
  const deadline = extractDeadline(msg.content);
  if (!deadline) return false;
  return new Date() > deadline;
}

// 获取显示用的消息内容（去掉机器标记）
function getDisplayContent(content: string): string {
  return content
    .replace(/\s*\[DEADLINE:[^\]]+\]/, '')
    .replace(/\s*\[TASKID:[^\]]+\]/, '')
    .replace(/\s*\[CANCELLED\]/, '');
}

const typeMap: Record<string, { label: string; icon: string; color: string }> = {
  assessment: { label: '测评提醒', icon: 'i-carbon-document', color: '#409eff' },
  report: { label: '报告通知', icon: 'i-carbon-chart-bar', color: '#67c23a' },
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
      messages.value = data.filter((m: Message) => ['assessment', 'report', 'system'].includes(m.type));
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

// 前往测评页面 - 直接开始答题
async function handleGoToAssessment(msg: Message) {
  if (!msg.isRead) {
    markMessageAsRead(msg.id);
    msg.isRead = true;
  }
  
  if (msg.relatedId) {
    loading.value = true;
    try {
      const { data, error } = await startAssessment({ scaleId: msg.relatedId });
      if (!error && data) {
        ElMessage.success('测评开始');
        router.push(`/student-module/assessment-take/${data.id}`);
      }
    } catch {
      ElMessage.warning('请在量表列表中查看您的测评');
      router.push('/public-module/scales');
    } finally {
      loading.value = false;
    }
  } else {
    router.push('/public-module/scales');
  }
}

// 前往报告页面
function handleGoToReport(msg: Message) {
  if (!msg.isRead) {
    markMessageAsRead(msg.id);
    msg.isRead = true;
  }
  // 跳转到报告列表页，用户可以查看最新报告
  router.push('/student-module/reports');
}

onMounted(() => {
  loadMessages();
});
</script>

<template>
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">通知</h2>
      <p class="page-desc">查看系统通知、测评提醒等（私人消息请前往私信页面）</p>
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
            <ElTabPane v-if="!isTeacher" label="测评提醒" name="assessment" />
            <ElTabPane v-if="!isTeacher" label="报告通知" name="report" />
            <ElTabPane label="系统通知" name="system" />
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
            <div class="message-text">{{ getDisplayContent(msg.content) }}</div>
            <div class="message-actions">
              <ElButton v-if="!msg.isRead" type="primary" link size="small" @click="handleMarkRead(msg)">
                标记已读
              </ElButton>
              <template v-if="msg.type === 'assessment'">
                <template v-if="isTaskCancelled(msg)">
                  <span class="text-orange-500 text-sm">任务已取消</span>
                </template>
                <template v-else-if="isAssessmentExpired(msg)">
                  <span class="text-gray-400 text-sm">已过截止时间</span>
                </template>
                <template v-else>
                  <ElButton 
                    type="success" 
                    link 
                    size="small" 
                    @click="handleGoToAssessment(msg)"
                  >
                    <i class="i-carbon-arrow-right mr-1" />前往测评
                  </ElButton>
                </template>
              </template>
              <ElButton 
                v-if="msg.type === 'report'" 
                type="success" 
                link 
                size="small" 
                @click="handleGoToReport(msg)"
              >
                <i class="i-carbon-document mr-1" />查看报告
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
