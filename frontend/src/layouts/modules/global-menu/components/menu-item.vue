<script setup lang="ts">
import { computed } from 'vue';
import { useChatStore } from '@/store/modules/chat';

interface Props {
  item: App.Global.Menu;
  index?: string;
}

const props = defineProps<Props>();
const chatStore = useChatStore();

const hasChildren = computed(() => props.item.children && props.item.children.length > 0);

// 判断是否是私信菜单，显示未读红点
const showUnreadBadge = computed(() => {
  // 检查当前菜单项或其routeKey是否匹配私信页面
  const isChatMenu = props.item.key === 'public-module_chat' || 
                     props.item.routeKey === 'public-module_chat';
  return isChatMenu && chatStore.hasUnread;
});

const unreadCount = computed(() => chatStore.unreadCount);
</script>

<template>
  <ElSubMenu v-if="hasChildren" :index="props.item.key">
    <template #title>
      <ElIcon>
        <component :is="props.item.icon" />
      </ElIcon>
      <span class="ib-ellipsis">{{ props.item.label }}</span>
    </template>
    <MenuItem v-for="child in props.item.children" :key="child.key" :item="child" :index="child.key"></MenuItem>
  </ElSubMenu>
  <ElMenuItem v-else :index="props.item.key">
    <ElIcon>
      <component :is="props.item.icon" />
    </ElIcon>
    <span class="ib-ellipsis">{{ props.item.label }}</span>
    <ElBadge v-if="showUnreadBadge" :value="unreadCount" :max="99" class="menu-badge" />
  </ElMenuItem>
</template>

<style scoped>
.ib-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  position: relative;
}

.menu-badge {
  margin-left: 8px;
}

.menu-badge :deep(.el-badge__content) {
  transform: scale(0.8);
}
</style>
