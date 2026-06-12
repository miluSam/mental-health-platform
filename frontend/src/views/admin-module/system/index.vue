<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchSystemConfigs, saveSystemConfig, fetchSystemMonitor, broadcastAnnouncement } from '@/service/api';
import { useSystemStore } from '@/store/modules/system';

defineOptions({ name: 'AdminSystemManage' });

const systemStore = useSystemStore();
const activeTab = ref('config');
const loading = ref(false);
const configs = ref<Api.Admin.SystemConfig[]>([]);
const monitor = ref<Api.Admin.SystemMonitor | null>(null);

// 配置表单
const configForm = ref({
  siteNameZh: '心理健康管理系统',
  siteNameEn: 'Mental Health System',
  copyright: '© 2026 心理健康管理系统',
  consultationDuration: 60,
  assessmentPeriod: 30,
  maxAppointmentsPerDay: 10
});

// 公告发布表单
const announcementForm = ref({
  title: '系统公告',
  content: '',
  targetRole: 'ALL' // ALL, STUDENT, TEACHER
});
const publishing = ref(false);

async function loadConfigs() {
  loading.value = true;
  const { data, error } = await fetchSystemConfigs();
  if (!error && data) {
    configs.value = data;
    // 填充表单
    data.forEach(c => {
      if (c.configKey === 'site_name_zh') configForm.value.siteNameZh = c.configValue;
      if (c.configKey === 'site_name_en') configForm.value.siteNameEn = c.configValue;
      if (c.configKey === 'copyright') configForm.value.copyright = c.configValue;
      if (c.configKey === 'consultation_duration') configForm.value.consultationDuration = parseInt(c.configValue) || 60;
      if (c.configKey === 'assessment_period') configForm.value.assessmentPeriod = parseInt(c.configValue) || 30;
      if (c.configKey === 'max_appointments_per_day') configForm.value.maxAppointmentsPerDay = parseInt(c.configValue) || 10;
    });
  }
  loading.value = false;
}

async function loadMonitor() {
  const { data, error } = await fetchSystemMonitor();
  if (!error && data) {
    monitor.value = data;
  }
}

async function saveConfig(key: string, value: string, description: string) {
  const { error } = await saveSystemConfig({
    configKey: key,
    configValue: value,
    configType: 'STRING',
    description
  });
  if (!error) {
    ElMessage.success('保存成功');
  }
}

async function handleSaveAll() {
  loading.value = true;
  try {
    await saveConfig('site_name_zh', configForm.value.siteNameZh, '站点名称(中文)');
    await saveConfig('site_name_en', configForm.value.siteNameEn, '站点名称(英文)');
    await saveConfig('copyright', configForm.value.copyright, '版权信息');
    await saveConfig('consultation_duration', String(configForm.value.consultationDuration), '咨询时长(分钟)');
    await saveConfig('assessment_period', String(configForm.value.assessmentPeriod), '测评周期(天)');
    await saveConfig('max_appointments_per_day', String(configForm.value.maxAppointmentsPerDay), '每日最大预约数');
    // 重置 systemStore 的加载状态，让其他页面重新加载配置
    systemStore.resetLoaded();
    ElMessage.success('配置保存成功，刷新页面后生效');
  } finally {
    loading.value = false;
  }
}

async function handlePublishAnnouncement() {
  if (!announcementForm.value.content.trim()) {
    ElMessage.warning('请输入公告内容');
    return;
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要发布公告吗？将发送给${announcementForm.value.targetRole === 'ALL' ? '所有学生和教师' : announcementForm.value.targetRole === 'STUDENT' ? '所有学生' : '所有教师'}`,
      '确认发布',
      { type: 'warning' }
    );
    
    publishing.value = true;
    const { data, error } = await broadcastAnnouncement(announcementForm.value);
    if (!error && data) {
      ElMessage.success(`公告发布成功，已发送给 ${data.sentCount} 位用户`);
      announcementForm.value.content = '';
    }
  } catch {
    // 用户取消
  } finally {
    publishing.value = false;
  }
}

onMounted(() => {
  loadConfigs();
  loadMonitor();
});
</script>

<template>
  <div class="flex-col-stretch gap-16px">
    <ElCard>
      <ElTabs v-model="activeTab">
        <ElTabPane label="系统配置" name="config">
          <ElForm v-loading="loading" :model="configForm" label-width="160px" class="max-w-700px">
            <ElDivider content-position="left">站点信息</ElDivider>
            <ElFormItem label="站点名称(中文)">
              <ElInput v-model="configForm.siteNameZh" placeholder="显示在左上角和登录页" />
            </ElFormItem>
            <ElFormItem label="站点名称(英文)">
              <ElInput v-model="configForm.siteNameEn" placeholder="English site name" />
            </ElFormItem>
            <ElFormItem label="版权信息">
              <ElInput v-model="configForm.copyright" placeholder="显示在页面底部" />
            </ElFormItem>
            
            <ElDivider content-position="left">咨询预约规则</ElDivider>
            <ElFormItem label="咨询时长(分钟)">
              <ElInputNumber v-model.number="configForm.consultationDuration" :min="30" :max="120" />
              <span class="ml-8px text-gray-400">每次咨询的默认时长</span>
            </ElFormItem>
            <ElFormItem label="每日最大预约数">
              <ElInputNumber v-model.number="configForm.maxAppointmentsPerDay" :min="1" :max="50" />
              <span class="ml-8px text-gray-400">每位教师每天最多接受的预约数</span>
            </ElFormItem>
            
            <ElDivider content-position="left">测评周期</ElDivider>
            <ElFormItem label="测评周期(天)">
              <ElInputNumber v-model.number="configForm.assessmentPeriod" :min="7" :max="365" />
              <span class="ml-8px text-gray-400">建议学生多久进行一次心理测评</span>
            </ElFormItem>
            
            <ElFormItem>
              <ElButton type="primary" @click="handleSaveAll">保存配置</ElButton>
            </ElFormItem>
          </ElForm>
        </ElTabPane>
        
        <ElTabPane label="发布公告" name="announcement">
          <ElForm :model="announcementForm" label-width="100px" class="max-w-600px">
            <ElAlert type="info" :closable="false" class="mb-16px">
              <template #title>
                发布公告会立即发送消息通知给目标用户，用户可在"消息通知"中查看
              </template>
            </ElAlert>
            <ElFormItem label="公告标题">
              <ElInput v-model="announcementForm.title" placeholder="请输入公告标题" />
            </ElFormItem>
            <ElFormItem label="发送对象">
              <ElRadioGroup v-model="announcementForm.targetRole">
                <ElRadio value="ALL">所有用户（学生+教师）</ElRadio>
                <ElRadio value="STUDENT">仅学生</ElRadio>
                <ElRadio value="TEACHER">仅教师</ElRadio>
              </ElRadioGroup>
            </ElFormItem>
            <ElFormItem label="公告内容">
              <ElInput v-model="announcementForm.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
            </ElFormItem>
            <ElFormItem>
              <ElButton type="primary" :loading="publishing" @click="handlePublishAnnouncement">
                发布公告
              </ElButton>
            </ElFormItem>
          </ElForm>
        </ElTabPane>

        <ElTabPane label="系统监控" name="monitor">
          <ElRow :gutter="16" v-if="monitor">
            <ElCol :xs="24" :md="8">
              <ElCard shadow="hover">
                <template #header>内存使用</template>
                <ElDescriptions :column="1" border>
                  <ElDescriptionsItem label="堆内存使用">{{ monitor.memory.heapUsed }} MB</ElDescriptionsItem>
                  <ElDescriptionsItem label="堆内存最大">{{ monitor.memory.heapMax }} MB</ElDescriptionsItem>
                  <ElDescriptionsItem label="非堆内存">{{ monitor.memory.nonHeapUsed }} MB</ElDescriptionsItem>
                </ElDescriptions>
              </ElCard>
            </ElCol>
            <ElCol :xs="24" :md="8">
              <ElCard shadow="hover">
                <template #header>运行时信息</template>
                <ElDescriptions :column="1" border>
                  <ElDescriptionsItem label="运行时长">{{ monitor.runtime.uptime }} 分钟</ElDescriptionsItem>
                  <ElDescriptionsItem label="JVM名称">{{ monitor.runtime.vmName }}</ElDescriptionsItem>
                  <ElDescriptionsItem label="JVM版本">{{ monitor.runtime.vmVersion }}</ElDescriptionsItem>
                </ElDescriptions>
              </ElCard>
            </ElCol>
            <ElCol :xs="24" :md="8">
              <ElCard shadow="hover">
                <template #header>系统信息</template>
                <ElDescriptions :column="1" border>
                  <ElDescriptionsItem label="CPU核心数">{{ monitor.system.processors }}</ElDescriptionsItem>
                  <ElDescriptionsItem label="操作系统">{{ monitor.system.osName }}</ElDescriptionsItem>
                  <ElDescriptionsItem label="Java版本">{{ monitor.system.javaVersion }}</ElDescriptionsItem>
                </ElDescriptions>
              </ElCard>
            </ElCol>
          </ElRow>
          <div class="mt-16px">
            <ElButton type="primary" @click="loadMonitor">
              <template #icon><icon-mdi-refresh /></template>
              刷新监控数据
            </ElButton>
          </div>
        </ElTabPane>
      </ElTabs>
    </ElCard>
  </div>
</template>
