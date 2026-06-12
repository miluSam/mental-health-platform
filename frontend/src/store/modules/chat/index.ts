import { ref, computed } from 'vue';
import { defineStore } from 'pinia';
import { SetupStoreId } from '@/enum';
import { fetchChatUnreadCount } from '@/service/api';

export const useChatStore = defineStore(SetupStoreId.Chat, () => {
  const unreadCount = ref(0);

  const hasUnread = computed(() => unreadCount.value > 0);

  async function loadUnreadCount() {
    try {
      const { data, error } = await fetchChatUnreadCount();
      if (!error && data) {
        unreadCount.value = data.count || 0;
      }
    } catch {
      // ignore
    }
  }

  function setUnreadCount(count: number) {
    unreadCount.value = count;
  }

  function incrementUnread() {
    unreadCount.value++;
  }

  function decrementUnread(count = 1) {
    unreadCount.value = Math.max(0, unreadCount.value - count);
  }

  function clearUnread() {
    unreadCount.value = 0;
  }

  return {
    unreadCount,
    hasUnread,
    loadUnreadCount,
    setUnreadCount,
    incrementUnread,
    decrementUnread,
    clearUnread
  };
});
