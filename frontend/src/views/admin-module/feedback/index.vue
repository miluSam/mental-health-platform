<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchAllFeedbacks, fetchFeedbackDetail, replyFeedback, updateFeedbackStatus } from '@/service/api';

defineOptions({ name: 'AdminFeedback' });

const loading = ref(false);
const feedbacks = ref<Api.Feedback.FeedbackVO[]>([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 筛选条件
const filterType = ref('');
const filterStatus = ref('');

// 详情弹窗
const detailDialogVisible = ref(false);
const currentFeedback = ref<Api.Feedback.FeedbackVO | null>(null);
const replyContent = ref('');

const feedbackTypes = [
  { label: '量表评价', value: 'SCALE_EVALUATION' },
  { label: '系统问题', value: 'SYSTEM_BUG' },
  { label: '功能建议', value: 'FEATURE_REQUEST' },
  { label: '一般反馈', value: 'GENERAL' }
];

const statusList = [
  { label: '待处理', value: 'PENDING' },
  { label: '处理中', value: 'PROCESSING' },
  { label: '已解决', value: 'RESOLVED' },
  { label: '已关闭', value: 'CLOSED' }
];

const statusMap: Record<string, { type: any }> = {
  PENDING: { type: 'warning' },
  PROCESSING: { type: 'primary' },
  RESOLVED: { type: 'success' },
  CLOSED: { type: 'info' }
};

async function loadFeedbacks() {
  loading.value = true;
  try {
    const { data, error } = await fetchAllFeedbacks({
      feedbackType: filterType.value || undefined,
      status: filterStatus.value || undefined,
      page: currentPage.value,
      size: pageSize.value
    });
    if (!error && data) {
      feedbacks.value = data.records || [];
      total.value = data.total || 0;
    }
  } finally {
    loading.value = false;
  }
}

async function handleViewDetail(row: Api.Feedback.FeedbackVO) {
  loading.value = true;
  try {
    const { data, error } = await fetchFeedbackDetail(row.id);
    if (!error && data) {
      currentFeedback.value = data;
      replyContent.value = data.adminReply || '';
      detailDialogVisible.value = true;
    }
  } finally {
    loading.value = false;
  }
}

async function handleReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容');
    return;
  }
  loading.value = true;
  try {
    const { error } = await replyFeedback(currentFeedback.value!.id, replyContent.value);
    if (!error) {
      ElMessage.success('回复成功');
      detailDialogVisible.value = false;
      loadFeedbacks();
    }
  } finally {
    loading.value = false;
  }
}

async function handleStatusChange(row: Api.Feedback.FeedbackVO, status: string) {
  const { error } = await updateFeedbackStatus(row.id, status);
  if (!error) {
    ElMessage.success('状态更新成功');
    loadFeedbacks();
  }
}

function handlePageChange(page: number) {
  currentPage.value = page;
  loadFeedbacks();
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

function renderRating(rating: number) {
  return '★'.repeat(rating) + '☆'.repeat(5 - rating);
}

onMounted(() => {
  loadFeedbacks();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">反馈管理</h2>
      <p class="page-desc">查看和处理用户反馈、量表评价</p>
    </div>
    
    <ElCard class="mt-4">
      <div class="flex gap-4 mb-4">
        <ElSelect v-model="filterType" placeholder="反馈类型" clearable @change="loadFeedbacks" style="width: 140px">
          <ElOption v-for="t in feedbackTypes" :key="t.value" :label="t.label" :value="t.value" />
        </ElSelect>
        <ElSelect v-model="filterStatus" placeholder="状态" clearable @change="loadFeedbacks" style="width: 120px">
          <ElOption v-for="s in statusList" :key="s.value" :label="s.label" :value="s.value" />
        </ElSelect>
      </div>
      
      <ElTable :data="feedbacks" v-loading="loading" stripe>
        <ElTableColumn prop="feedbackTypeText" label="类型" width="100" />
        <ElTableColumn prop="title" label="标题" min-width="200" />
        <ElTableColumn prop="userName" label="用户" width="100" />
        <ElTableColumn label="评分" width="120">
          <template #default="{ row }">
            <span v-if="row.rating" class="text-yellow-500">{{ renderRating(row.rating) }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="100">
          <template #default="{ row }">
            <ElTag :type="statusMap[row.status]?.type || 'info'">{{ row.statusText }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdTime) }}</template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <ElButton type="primary" link @click="handleViewDetail(row)">查看</ElButton>
              <ElDropdown @command="(cmd: string) => handleStatusChange(row, cmd)">
                <ElButton type="primary" link>状态<i class="i-carbon-chevron-down ml-1" /></ElButton>
                <template #dropdown>
                  <ElDropdownMenu>
                    <ElDropdownItem v-for="s in statusList" :key="s.value" :command="s.value">
                      {{ s.label }}
                    </ElDropdownItem>
                  </ElDropdownMenu>
                </template>
              </ElDropdown>
            </div>
          </template>
        </ElTableColumn>
      </ElTable>
      
      <div class="flex justify-end mt-4">
        <ElPagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </ElCard>

    <!-- 详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" title="反馈详情" width="600px">
      <div v-if="currentFeedback" class="feedback-detail">
        <div class="detail-row">
          <span class="label">类型：</span>
          <ElTag>{{ currentFeedback.feedbackTypeText }}</ElTag>
        </div>
        <div class="detail-row">
          <span class="label">用户：</span>
          <span>{{ currentFeedback.userName }}</span>
        </div>
        <div v-if="currentFeedback.relatedName" class="detail-row">
          <span class="label">关联：</span>
          <span>{{ currentFeedback.relatedName }}</span>
        </div>
        <div v-if="currentFeedback.rating" class="detail-row">
          <span class="label">评分：</span>
          <span class="text-yellow-500 text-lg">{{ renderRating(currentFeedback.rating) }}</span>
        </div>
        <div class="detail-row">
          <span class="label">标题：</span>
          <span class="font-semibold">{{ currentFeedback.title }}</span>
        </div>
        <div class="detail-row">
          <span class="label">内容：</span>
        </div>
        <div class="detail-content">{{ currentFeedback.content }}</div>
        <div class="detail-row">
          <span class="label">状态：</span>
          <ElTag :type="statusMap[currentFeedback.status]?.type || 'info'">{{ currentFeedback.statusText }}</ElTag>
        </div>
        <div class="detail-row">
          <span class="label">时间：</span>
          <span>{{ formatDateTime(currentFeedback.createdTime) }}</span>
        </div>
        
        <ElDivider />
        
        <div class="reply-section">
          <div class="label mb-2">管理员回复：</div>
          <!-- 已有回复时显示回复内容 -->
          <div v-if="currentFeedback.adminReply" class="reply-content">
            {{ currentFeedback.adminReply }}
          </div>
          <!-- 未回复时显示输入框 -->
          <ElInput v-else v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </div>
      </div>
      <template #footer>
        <ElButton @click="detailDialogVisible = false">关闭</ElButton>
        <ElButton v-if="!currentFeedback?.adminReply" type="primary" @click="handleReply" :loading="loading">提交回复</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.feedback-detail { }
.detail-row { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.detail-row .label { color: #666; min-width: 60px; }
.detail-content { background: #f5f7fa; padding: 12px; border-radius: 8px; margin-bottom: 16px; line-height: 1.6; }
.reply-section { margin-top: 16px; }
.reply-content { background: #f0f9eb; padding: 12px; border-radius: 8px; line-height: 1.6; color: #67c23a; border: 1px solid #e1f3d8; }
.action-buttons { display: flex; align-items: center; gap: 8px; }
</style>
