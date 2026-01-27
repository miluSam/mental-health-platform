<script setup lang="ts">
import { ref } from 'vue';
import { useAuthStore } from '@/store/modules/auth';
import { useRouter } from 'vue-router';

defineOptions({ name: 'UserCenter' });

const authStore = useAuthStore();
const router = useRouter();

// 学生端功能菜单
const studentMenus = [
  {
    title: '测评相关',
    icon: 'mdi:clipboard-text',
    items: [
      { name: '我的测评记录', path: '/user-center/assessments', icon: 'mdi:format-list-bulleted' },
      { name: '测评报告查看', path: '/user-center/reports', icon: 'mdi:file-document' },
      { name: '测评进度跟踪', path: '/user-center/progress', icon: 'mdi:chart-line' }
    ]
  },
  {
    title: '咨询相关',
    icon: 'mdi:account-voice',
    items: [
      { name: '咨询预约管理', path: '/user-center/appointments', icon: 'mdi:calendar-clock' },
      { name: '咨询记录查看', path: '/user-center/consultation-records', icon: 'mdi:history' },
      { name: '干预建议查看', path: '/user-center/interventions', icon: 'mdi:lightbulb' }
    ]
  },
  {
    title: '个人管理',
    icon: 'mdi:account-cog',
    items: [
      { name: '个人资料维护', path: '/user-center/profile', icon: 'mdi:account-edit' },
      { name: '消息通知中心', path: '/user-center/messages', icon: 'mdi:bell' },
      { name: '收藏内容管理', path: '/user-center/favorites', icon: 'mdi:star' }
    ]
  }
];

// 教师端功能菜单
const teacherMenus = [
  {
    title: '学生管理',
    icon: 'mdi:account-group',
    items: [
      { name: '负责学生列表', path: '/user-center/students', icon: 'mdi:account-multiple' },
      { name: '重点关注学生', path: '/user-center/focus-students', icon: 'mdi:account-alert' },
      { name: '学生数据分析', path: '/user-center/student-analysis', icon: 'mdi:chart-box' }
    ]
  },
  {
    title: '咨询管理',
    icon: 'mdi:calendar-check',
    items: [
      { name: '预约申请处理', path: '/user-center/appointment-requests', icon: 'mdi:calendar-plus' },
      { name: '咨询记录管理', path: '/user-center/consultation-manage', icon: 'mdi:file-document-edit' },
      { name: '服务统计查看', path: '/user-center/service-stats', icon: 'mdi:chart-pie' }
    ]
  },
  {
    title: '数据分析',
    icon: 'mdi:chart-bar',
    items: [
      { name: '群体数据统计', path: '/user-center/group-stats', icon: 'mdi:chart-areaspline' },
      { name: '趋势分析图表', path: '/user-center/trend-analysis', icon: 'mdi:chart-timeline-variant' },
      { name: '报表导出功能', path: '/user-center/export', icon: 'mdi:file-export' }
    ]
  }
];

// 根据用户类型显示不同菜单（目前所有人都能看到）
const allMenus = ref([...studentMenus, ...teacherMenus]);

function navigateTo(path: string) {
  router.push(path);
}
</script>

<template>
  <div class="user-center-container">
    <!-- 用户信息卡片 -->
    <ElCard class="user-info-card mb-4">
      <div class="flex items-center gap-4">
        <ElAvatar :size="80" class="bg-primary">
          <span class="text-2xl">{{ authStore.userInfo.realName?.charAt(0) }}</span>
        </ElAvatar>
        <div class="flex-1">
          <h2 class="text-2xl font-bold mb-2">{{ authStore.userInfo.realName }}</h2>
          <div class="text-gray-500">
            <p>用户名：{{ authStore.userInfo.username }}</p>
            <p>身份：{{ authStore.userInfo.userType === 'STUDENT' ? '学生' : authStore.userInfo.userType === 'TEACHER' ? '教师' : '管理员' }}</p>
          </div>
        </div>
        <ElButton type="primary" @click="navigateTo('/user-center/profile')">
          编辑资料
        </ElButton>
      </div>
    </ElCard>

    <!-- 功能菜单 -->
    <div class="menu-grid">
      <ElCard v-for="menu in allMenus" :key="menu.title" class="menu-section">
        <template #header>
          <div class="flex items-center gap-2">
            <ElIcon :size="20">
              <component :is="menu.icon" />
            </ElIcon>
            <span class="font-bold">{{ menu.title }}</span>
          </div>
        </template>
        <div class="menu-items">
          <div
            v-for="item in menu.items"
            :key="item.path"
            class="menu-item"
            @click="navigateTo(item.path)"
          >
            <ElIcon :size="18" class="text-primary">
              <component :is="item.icon" />
            </ElIcon>
            <span>{{ item.name }}</span>
            <ElIcon class="ml-auto text-gray-400">
              <i-mdi:chevron-right />
            </ElIcon>
          </div>
        </div>
      </ElCard>
    </div>
  </div>
</template>

<style scoped>
.user-center-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.user-info-card {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.menu-section {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.menu-section:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.menu-items {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.menu-item:hover {
  background-color: var(--el-fill-color-light);
}
</style>
