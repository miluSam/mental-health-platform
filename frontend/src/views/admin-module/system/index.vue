<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchSystemConfigs, saveSystemConfig, fetchSystemMonitor } from '@/service/api';

defineOptions({ name: 'AdminSystemManage' });

const activeTab = ref('config');
const loading = ref(false);
const configs = ref<Api.Admin.SystemConfig[]>([]);
const monitor = ref<Api.Admin.SystemMonitor | null>(null);

// 配置表单
const configForm = ref({
  siteName: '',
  consultationDuration: 60,
  assessmentPeriod: 30,
  maxAppointmentsPerDay: 10,
  systemNotice: ''
});

async function loadConfigs() {
  loading.value = true;
  const { data, error } = await fetchSystemConfigs();
  if (!error && data) {
    configs.value = data;
    // 填充表单
    data.forEach(c => {
      if (c.configKey === 'site_name') configForm.value.siteName = c.configValue;
      if (c.configKey === 'consultation_duration') configForm.value.consultationDuration = parseInt(c.configValue) || 60;
      if (c.configKey === 'assessment_period') configForm.value.assessmentPeriod = parseInt(c.configValue) || 30;
      if (c.configKey === 'max_appointments_per_day') configForm.value.maxAppointmentsPerDay = parseInt(c.configValue) || 10;
      if (c.configKey === 'system_notice') configForm.value.systemNotice = c.configValue;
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
    await saveConfig('site_name', configForm.value.siteName, '站点名称');
    await saveConfig('consultation_duration', String(configForm.value.consultationDuration), '咨询时长(分钟)');
    await saveConfig('assessment_period', String(configForm.value.assessmentPeriod), '测评周期(天)');
    await saveConfig('max_appointments_per_day', String(configForm.value.maxAppointmentsPerDay), '每日最大预约数');
    await saveConfig('system_notice', configForm.value.systemNotice, '系统公告');
    ElMessage.success('配置保存成功');
  } finally {
    loading.value = false;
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
          <ElForm v-loading="loading" :model="configForm" label-width="140px" class="max-w-600px">
            <ElFormItem label="站点名称">
              <ElInput v-model="configForm.siteName" placeholder="请输入站点名称" />
            </ElFormItem>
            <ElFormItem label="咨询时长(分钟)">
              <ElInputNumber v-model.number="configForm.consultationDuration" :min="30" :max="120" />
            </ElFormItem>
            <ElFormItem label="测评周期(天)">
              <ElInputNumber v-model.number="configForm.assessmentPeriod" :min="7" :max="365" />
            </ElFormItem>
            <ElFormItem label="每日最大预约数">
              <ElInputNumber v-model.number="configForm.maxAppointmentsPerDay" :min="1" :max="50" />
            </ElFormItem>
            <ElFormItem label="系统公告">
              <ElInput v-model="configForm.systemNotice" type="textarea" :rows="4" placeholder="请输入系统公告内容" />
            </ElFormItem>
            <ElFormItem>
              <ElButton type="primary" @click="handleSaveAll">保存配置</ElButton>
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
