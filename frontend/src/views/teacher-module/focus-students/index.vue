<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';

defineOptions({ name: 'FocusStudents' });

const activeTab = ref('all');

const focusStudents = ref([
  {
    id: 1,
    studentNo: '2024002',
    name: '李四',
    gender: '女',
    grade: '2024级',
    class: '1班',
    phone: '139****5678',
    focusReason: '测评显示中度抑郁倾向',
    focusDate: '2024-01-10',
    latestAssessment: 'SDS抑郁自评',
    riskLevel: 'medium',
    totalScore: 72,
    followUpCount: 3,
    lastFollowUp: '2024-01-20',
    status: 'following'
  },
  {
    id: 2,
    studentNo: '2024003',
    name: '王五',
    gender: '男',
    grade: '2024级',
    class: '2班',
    phone: '137****9012',
    focusReason: '测评显示高度焦虑，需要紧急干预',
    focusDate: '2024-01-12',
    latestAssessment: 'SAS焦虑自评',
    riskLevel: 'high',
    totalScore: 95,
    followUpCount: 5,
    lastFollowUp: '2024-01-22',
    status: 'urgent'
  },
  {
    id: 3,
    studentNo: '2023015',
    name: '赵六',
    gender: '女',
    grade: '2023级',
    class: '3班',
    phone: '136****3456',
    focusReason: '人际关系困扰，情绪不稳定',
    focusDate: '2024-01-05',
    latestAssessment: 'SCL-90',
    riskLevel: 'medium',
    totalScore: 78,
    followUpCount: 2,
    lastFollowUp: '2024-01-18',
    status: 'improved'
  }
]);

const riskLevelMap: Record<string, { label: string; type: any }> = {
  low: { label: '低风险', type: 'success' },
  medium: { label: '中风险', type: 'warning' },
  high: { label: '高风险', type: 'danger' }
};

const statusMap: Record<string, { label: string; type: any; icon: string }> = {
  urgent: { label: '紧急关注', type: 'danger', icon: 'i-carbon-warning-alt' },
  following: { label: '持续跟进', type: 'warning', icon: 'i-carbon-view' },
  improved: { label: '情况好转', type: 'success', icon: 'i-carbon-checkmark' }
};

const filteredStudents = computed(() => {
  if (activeTab.value === 'all') {
    return focusStudents.value;
  }
  return focusStudents.value.filter(item => item.status === activeTab.value);
});

function handleViewDetail(row: any) {
  ElMessage.info(`查看学生详情：${row.name}`);
}

function handleFollowUp(row: any) {
  ElMessage.info(`添加跟进记录：${row.name}`);
}

function handleRemoveFocus(row: any) {
  ElMessageBox.confirm('确定要取消对该学生的重点关注吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = focusStudents.value.findIndex(item => item.id === row.id);
    if (index > -1) {
      focusStudents.value.splice(index, 1);
      ElMessage.success('已取消重点关注');
    }
  }).catch(() => {});
}

function handleExport() {
  ElMessage.success('导出重点关注学生数据');
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">重点关注学生</h2>
      <p class="page-desc">管理需要重点关注的学生，记录跟进情况</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部" name="all" />
            <ElTabPane label="紧急关注" name="urgent" />
            <ElTabPane label="持续跟进" name="following" />
            <ElTabPane label="情况好转" name="improved" />
          </ElTabs>
          <ElButton type="success" @click="handleExport">
            <i class="i-carbon-download mr-1" />
            导出数据
          </ElButton>
        </div>
      </template>
      
      <div v-if="filteredStudents.length > 0" class="students-grid">
        <ElCard 
          v-for="student in filteredStudents" 
          :key="student.id" 
          class="student-card"
          shadow="hover"
        >
          <div class="student-header">
            <div class="flex items-start justify-between">
              <div class="student-info">
                <div class="flex items-center gap-3">
                  <ElAvatar :size="50">
                    <i class="i-carbon-user-avatar text-3xl" />
                  </ElAvatar>
                  <div>
                    <div class="student-name">{{ student.name }}</div>
                    <div class="student-meta">
                      {{ student.studentNo }} · {{ student.grade }} {{ student.class }}
                    </div>
                  </div>
                </div>
              </div>
              <div class="flex flex-col items-end gap-2">
                <ElTag :type="statusMap[student.status].type">
                  <i :class="statusMap[student.status].icon" />
                  {{ statusMap[student.status].label }}
                </ElTag>
                <ElTag :type="riskLevelMap[student.riskLevel].type">
                  {{ riskLevelMap[student.riskLevel].label }}
                </ElTag>
              </div>
            </div>
          </div>
          
          <div class="student-content">
            <div class="focus-reason">
              <div class="reason-label">
                <i class="i-carbon-warning-alt" />
                关注原因
              </div>
              <div class="reason-text">{{ student.focusReason }}</div>
            </div>
            
            <div class="info-grid">
              <div class="info-item">
                <div class="info-label">关注日期</div>
                <div class="info-value">{{ student.focusDate }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">最近测评</div>
                <div class="info-value">{{ student.latestAssessment }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">测评分数</div>
                <div class="info-value">{{ student.totalScore }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">跟进次数</div>
                <div class="info-value">{{ student.followUpCount }} 次</div>
              </div>
              <div class="info-item">
                <div class="info-label">最近跟进</div>
                <div class="info-value">{{ student.lastFollowUp }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">联系电话</div>
                <div class="info-value">{{ student.phone }}</div>
              </div>
            </div>
          </div>
          
          <div class="student-actions">
            <ElButton type="primary" size="small" @click="handleViewDetail(student)">
              <i class="i-carbon-view mr-1" />
              查看详情
            </ElButton>
            <ElButton type="success" size="small" @click="handleFollowUp(student)">
              <i class="i-carbon-add mr-1" />
              添加跟进
            </ElButton>
            <ElButton type="danger" size="small" @click="handleRemoveFocus(student)">
              <i class="i-carbon-close mr-1" />
              取消关注
            </ElButton>
          </div>
        </ElCard>
      </div>
      
      <div v-else class="py-8">
        <ElEmpty description="暂无重点关注学生" />
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>


<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.page-desc {
  color: #666;
  font-size: 14px;
}

.students-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(450px, 1fr));
  gap: 20px;
}

.student-card {
  transition: all 0.3s;
}

.student-header {
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.student-info {
  flex: 1;
}

.student-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 4px;
}

.student-meta {
  font-size: 13px;
  color: #666;
}

.student-content {
  margin-bottom: 16px;
}

.focus-reason {
  margin-bottom: 16px;
  padding: 12px;
  background: #fff3e0;
  border-left: 3px solid #ff9800;
  border-radius: 4px;
}

.reason-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #e65100;
  margin-bottom: 6px;
}

.reason-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}

.info-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.info-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.student-actions {
  display: flex;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}
</style>
