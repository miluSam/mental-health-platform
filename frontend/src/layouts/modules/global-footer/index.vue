<script setup lang="ts">
import { onMounted } from 'vue';
import { useSystemStore } from '@/store/modules/system';

defineOptions({
  name: 'GlobalFooter'
});

const systemStore = useSystemStore();

onMounted(() => {
  systemStore.loadConfigs();
});
</script>

<template>
  <DarkModeContainer class="h-full flex-center">
    <span class="text-gray-500">{{ systemStore.copyright }}</span>
  </DarkModeContainer>
</template>

<style scoped></style>
