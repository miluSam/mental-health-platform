import { ref, computed } from 'vue';
import { defineStore } from 'pinia';
import { SetupStoreId } from '@/enum';
import { request } from '@/service/request';

interface SystemConfig {
  configKey: string;
  configValue: string;
}

export const useSystemStore = defineStore(SetupStoreId.System || 'system', () => {
  const siteNameZh = ref('心理健康管理系统');
  const siteNameEn = ref('Mental Health System');
  const copyright = ref('© 2026 心理健康管理系统');
  const consultationDuration = ref(60);
  const assessmentPeriod = ref(30);
  const maxAppointmentsPerDay = ref(10);
  const loaded = ref(false);

  // 根据当前语言返回站点名称
  const siteName = computed(() => {
    // 可以根据 i18n 的当前语言来决定返回哪个
    return siteNameZh.value;
  });

  // 加载公开配置（无需认证，用于登录页等）
  async function loadConfigs() {
    if (loaded.value) return;
    
    try {
      // 使用公开接口，无需认证
      const { data, error } = await request<SystemConfig[]>({
        url: '/public/system/configs',
        method: 'get'
      });
      
      if (!error && data) {
        data.forEach(c => {
          if (c.configKey === 'site_name_zh') siteNameZh.value = c.configValue;
          if (c.configKey === 'site_name_en') siteNameEn.value = c.configValue;
          if (c.configKey === 'copyright') copyright.value = c.configValue;
        });
        loaded.value = true;
      }
    } catch (e) {
      console.warn('加载系统配置失败', e);
    }
  }

  // 加载全部配置（需要管理员权限）
  async function loadAllConfigs() {
    try {
      const { data, error } = await request<SystemConfig[]>({
        url: '/admin/system/configs',
        method: 'get'
      });
      
      if (!error && data) {
        data.forEach(c => {
          if (c.configKey === 'site_name_zh') siteNameZh.value = c.configValue;
          if (c.configKey === 'site_name_en') siteNameEn.value = c.configValue;
          if (c.configKey === 'copyright') copyright.value = c.configValue;
          if (c.configKey === 'consultation_duration') consultationDuration.value = parseInt(c.configValue) || 60;
          if (c.configKey === 'assessment_period') assessmentPeriod.value = parseInt(c.configValue) || 30;
          if (c.configKey === 'max_appointments_per_day') maxAppointmentsPerDay.value = parseInt(c.configValue) || 10;
        });
      }
    } catch (e) {
      console.warn('加载全部系统配置失败', e);
    }
  }

  // 重置加载状态（配置更新后调用）
  function resetLoaded() {
    loaded.value = false;
  }

  return {
    siteNameZh,
    siteNameEn,
    siteName,
    copyright,
    consultationDuration,
    assessmentPeriod,
    maxAppointmentsPerDay,
    loaded,
    loadConfigs,
    loadAllConfigs,
    resetLoaded
  };
});
