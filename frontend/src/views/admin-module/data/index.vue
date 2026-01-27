<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'AdminData' });

const activeTab = ref('backup');

const backupRecords = ref([
  {
    id: 1,
    fileName: 'backup_20240125_103000.sql',
    size: '125.6 MB',
    type: 'manual',
    status: 'success',
    createTime: '2024-01-25 10:30:00'
  },
  {
    id: 2,
    fileName: 'backup_20240120_020000.sql',
    size: '118.3 MB',
    type: 'auto',
    status: 'success',
    createTime: '2024-01-20 02:00:00'
  }
]);

const overallStats = ref({
  totalStudents: 1234,
  completedAssessments: 856,
  avgScore: 75.6,
  riskRate: 30.6,
  lowRisk: 595,
  mediumRisk: 195,
  highRisk: 66
});

const gradeStats = ref([
  { grade: '2024级', total: 320, avgScore: 78.5, riskRate: 28.1 },
  { grade: '2023级', total: 298, avgScore: 76.2, riskRate: 31.5 },
  { grade: '2022级', total: 276, avgScore: 74.8, riskRate: 32.6 },
  { grade: '2021级', total: 340, avgScore: 73.1, riskRate: 23.2 }
]);

function handleBackup() {
  ElMessage.success('数据备份已开始');
}

function handleRestore(row: any) {
  ElMessage.warning(`恢复备份：${row.fileName}`);
}

function handleDownload(row: any) {
  ElMessage.success(`下载备份：${row.fileName}`);
}

function handleGenerateReport() {
  ElMessage.success('正在生成全校心理健康分析报告');
}

function handleExportData() {
  ElMessage.success('导出统计数据');
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">数据管理</h2>
      <p class="page-desc">数据备份恢复、统计分析和报告生成</p>
    </div>
    
    <ElCard class="mt-4">
      <ElTabs v-model="activeTab">
        <!-- 数据备份 -->
        <ElTabPane label="数据备份" name="backup">
          <div class="tab-content">
            <div class="mb-4">
              <ElButton type="primary" @click="handleBackup">
                <i class="i-carbon-save mr-1" />
                立即备份
              </ElButton>
            </div>
            <ElTable :data="backupRecords" stripe>
              <ElTableColumn prop="fileName" label="文件名" min-width="250" />
              <ElTableColumn prop="size" label="大小" width="120" />
              <ElTableColumn label="类型" width="100">
                <template #default="{ row }">
                  <ElTag :type="row.type === 'manual' ? 'primary' : 'info'">
                    {{ row.type === 'manual' ? '手动' : '自动' }}
                  </ElTag>
                </template>
              </ElTableColumn>
              <ElTableColumn label="状态" width="100">
                <template #default="{ row }">
                  <ElTag :type="row.status === 'success' ? 'success' : 'danger'">
                    {{ row.status === 'success' ? '成功' : '失败' }}
                  </ElTag>
                </template>
              </ElTableColumn>
              <ElTableColumn prop="createTime" label="备份时间" width="180" />
              <ElTableColumn label="操作" width="200">
                <template #default="{ row }">
                  <ElSpace>
                    <ElButton type="warning" link @click="handleRestore(row)">
                      恢复
                    </ElButton>
                    <ElButton type="primary" link @click="handleDownload(row)">
                      下载
                    </ElButton>
                    <ElButton type="danger" link>
                      删除
                    </ElButton>
                  </ElSpace>
                </template>
              </ElTableColumn>
            </ElTable>
          </div>
        </ElTabPane>
        
        <!-- 整体统计 -->
        <ElTabPane label="整体统计" name="overall">
          <div class="tab-content">
            <div class="mb-4">
              <ElButton type="success" @click="handleExportData">
                <i class="i-carbon-download mr-1" />
                导出数据
              </ElButton>
            </div>
            
            <ElRow :gutter="20" class="mb-4">
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-content">
                    <div class="stat-label">总学生数</div>
                    <div class="stat-value">{{ overallStats.totalStudents }}</div>
                  </div>
                </ElCard>
              </ElCol>
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-content">
                    <div class="stat-label">完成测评</div>
                    <div class="stat-value text-green-500">{{ overallStats.completedAssessments }}</div>
                  </div>
                </ElCard>
              </ElCol>
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-content">
                    <div class="stat-label">平均分数</div>
                    <div class="stat-value text-blue-500">{{ overallStats.avgScore }}</div>
                  </div>
                </ElCard>
              </ElCol>
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-content">
                    <div class="stat-label">风险率</div>
                    <div class="stat-value text-red-500">{{ overallStats.riskRate }}%</div>
                  </div>
                </ElCard>
              </ElCol>
            </ElRow>
            
            <ElCard class="mb-4">
              <template #header>
                <span class="font-semibold">风险分布</span>
              </template>
              <div class="risk-distribution">
                <div class="risk-item">
                  <div class="risk-label">低风险</div>
                  <div class="risk-value text-green-500">{{ overallStats.lowRisk }}</div>
                  <ElProgress 
                    :percentage="(overallStats.lowRisk / overallStats.completedAssessments * 100)" 
                    color="#67c23a"
                  />
                </div>
                <div class="risk-item">
                  <div class="risk-label">中风险</div>
                  <div class="risk-value text-orange-500">{{ overallStats.mediumRisk }}</div>
                  <ElProgress 
                    :percentage="(overallStats.mediumRisk / overallStats.completedAssessments * 100)" 
                    color="#e6a23c"
                  />
                </div>
                <div class="risk-item">
                  <div class="risk-label">高风险</div>
                  <div class="risk-value text-red-500">{{ overallStats.highRisk }}</div>
                  <ElProgress 
                    :percentage="(overallStats.highRisk / overallStats.completedAssessments * 100)" 
                    color="#f56c6c"
                  />
                </div>
              </div>
            </ElCard>
            
            <ElCard>
              <template #header>
                <span class="font-semibold">各年级统计</span>
              </template>
              <ElTable :data="gradeStats" stripe>
                <ElTableColumn prop="grade" label="年级" width="120" />
                <ElTableColumn prop="total" label="总人数" width="100" />
                <ElTableColumn prop="avgScore" label="平均分" width="100" />
                <ElTableColumn label="风险率" width="200">
                  <template #default="{ row }">
                    <div class="flex items-center gap-2">
                      <span>{{ row.riskRate }}%</span>
                      <ElProgress :percentage="row.riskRate" :show-text="false" />
                    </div>
                  </template>
                </ElTableColumn>
              </ElTable>
            </ElCard>
          </div>
        </ElTabPane>
        
        <!-- 分析报告 -->
        <ElTabPane label="分析报告" name="report">
          <div class="tab-content">
            <div class="report-generator">
              <ElCard>
                <template #header>
                  <span class="font-semibold">生成全校心理健康分析报告</span>
                </template>
                <div class="generator-content">
                  <ElForm label-width="120px" style="max-width: 600px">
                    <ElFormItem label="报告周期">
                      <ElSelect placeholder="请选择">
                        <ElOption label="本学期" value="semester" />
                        <ElOption label="本学年" value="year" />
                        <ElOption label="自定义" value="custom" />
                      </ElSelect>
                    </ElFormItem>
                    <ElFormItem label="包含内容">
                      <ElCheckboxGroup>
                        <ElCheckbox label="整体数据统计" checked />
                        <ElCheckbox label="年级对比分析" checked />
                        <ElCheckbox label="专业分布分析" checked />
                        <ElCheckbox label="趋势变化分析" checked />
                        <ElCheckbox label="风险预警建议" checked />
                      </ElCheckboxGroup>
                    </ElFormItem>
                    <ElFormItem>
                      <ElButton type="primary" size="large" @click="handleGenerateReport">
                        <i class="i-carbon-document mr-1" />
                        生成报告
                      </ElButton>
                    </ElFormItem>
                  </ElForm>
                  
                  <ElDivider />
                  
                  <div class="report-desc">
                    <h4>报告说明</h4>
                    <p>该报告将包含以下内容：</p>
                    <ul>
                      <li>全校学生心理健康整体状况分析</li>
                      <li>各年级、各专业风险分布对比</li>
                      <li>年度变化趋势分析</li>
                      <li>重点关注学生群体特征</li>
                      <li>干预措施效果评估</li>
                      <li>教育决策建议</li>
                    </ul>
                  </div>
                </div>
              </ElCard>
            </div>
          </div>
        </ElTabPane>
      </ElTabs>
    </ElCard>
  </div>
</template>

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

.tab-content {
  padding: 20px 0;
}

.stat-card {
  text-align: center;
}

.stat-content {
  padding: 20px 0;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
}

.risk-distribution {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  padding: 20px;
}

.risk-item {
  text-align: center;
}

.risk-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.risk-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 12px;
}

.report-generator {
  max-width: 800px;
  margin: 0 auto;
}

.generator-content {
  padding: 20px;
}

.report-desc {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.report-desc h4 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}

.report-desc p {
  color: #666;
  margin-bottom: 12px;
}

.report-desc ul {
  list-style: disc;
  padding-left: 24px;
  color: #666;
}

.report-desc li {
  margin-bottom: 8px;
}
</style>
