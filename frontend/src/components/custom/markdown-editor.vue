<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import Vditor from 'vditor';
import 'vditor/dist/index.css';
import { localStg } from '@/utils/storage';

defineOptions({ name: 'MarkdownEditor' });

interface Props {
  modelValue?: string;
  height?: number;
  placeholder?: string;
  mode?: 'wysiwyg' | 'ir' | 'sv';
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  height: 500,
  placeholder: '请输入文章内容...',
  mode: 'ir'
});

const emit = defineEmits<{
  'update:modelValue': [value: string];
}>();

const editorRef = ref<HTMLDivElement>();
let vditor: Vditor | null = null;

// 获取后端基础URL
const getBaseUrl = () => {
  const env = import.meta.env;
  return env.VITE_SERVICE_BASE_URL || 'http://localhost:8080/api';
};

onMounted(() => {
  if (!editorRef.value) return;
  
  vditor = new Vditor(editorRef.value, {
    height: props.height,
    mode: props.mode,
    placeholder: props.placeholder,
    theme: 'classic',
    icon: 'material',
    cache: {
      enable: false
    },
    toolbar: [
      'emoji',
      'headings',
      'bold',
      'italic',
      'strike',
      'link',
      '|',
      'list',
      'ordered-list',
      'check',
      'outdent',
      'indent',
      '|',
      'quote',
      'line',
      'code',
      'inline-code',
      'insert-before',
      'insert-after',
      '|',
      'upload',
      'table',
      '|',
      'undo',
      'redo',
      '|',
      'fullscreen',
      'edit-mode',
      {
        name: 'more',
        toolbar: [
          'both',
          'code-theme',
          'content-theme',
          'export',
          'outline',
          'preview',
          'devtools',
          'info',
          'help'
        ]
      }
    ],
    upload: {
      url: `${getBaseUrl()}/upload/image`,
      fieldName: 'file',
      max: 50 * 1024 * 1024, // 50MB，后端会压缩
      accept: 'image/*',
      multiple: false,
      withCredentials: false,
      headers: {
        Authorization: `Bearer ${localStg.get('token') || ''}`
      },
      format: (files: File[], responseText: string) => {
        // 解析后端返回的JSON，转换为Vditor需要的格式
        try {
          const res = JSON.parse(responseText);
          if (res.code === 200 && res.data) {
            // 返回完整的图片URL，后端有context-path /api
            const imageUrl = `${getBaseUrl()}${res.data}`;
            return JSON.stringify({
              msg: '',
              code: 0,
              data: {
                errFiles: [],
                succMap: {
                  [files[0]?.name || 'image']: imageUrl
                }
              }
            });
          }
        } catch (e) {
          console.error('图片上传响应解析失败', e);
        }
        return responseText;
      }
    },
    after: () => {
      if (props.modelValue) {
        vditor?.setValue(props.modelValue);
      }
    },
    input: (value: string) => {
      emit('update:modelValue', value);
    },
    blur: (value: string) => {
      emit('update:modelValue', value);
    }
  });
});

watch(() => props.modelValue, (newVal) => {
  if (vditor && newVal !== vditor.getValue()) {
    vditor.setValue(newVal || '');
  }
});

onBeforeUnmount(() => {
  vditor?.destroy();
  vditor = null;
});

// 暴露方法
defineExpose({
  getValue: () => vditor?.getValue() || '',
  setValue: (val: string) => vditor?.setValue(val),
  getHTML: () => vditor?.getHTML() || '',
  focus: () => vditor?.focus()
});
</script>

<template>
  <div ref="editorRef" class="markdown-editor"></div>
</template>

<style scoped>
.markdown-editor {
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0;
  overflow: hidden;
  box-sizing: border-box;
}

:deep(.vditor) {
  --toolbar-background-color: var(--el-bg-color);
  --panel-background-color: var(--el-bg-color);
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  box-sizing: border-box !important;
}

:deep(.vditor-toolbar) {
  border-bottom: 1px solid var(--el-border-color);
  flex-wrap: wrap;
  width: 100% !important;
  max-width: 100% !important;
  box-sizing: border-box !important;
}

:deep(.vditor-content) {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  overflow-x: hidden !important;
  box-sizing: border-box !important;
}

:deep(.vditor-ir) {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  overflow-x: hidden !important;
  box-sizing: border-box !important;
}

:deep(.vditor-ir pre.vditor-reset) {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  overflow-x: hidden !important;
  box-sizing: border-box !important;
}

:deep(.vditor-sv) {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  box-sizing: border-box !important;
}

:deep(.vditor-wysiwyg) {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  overflow-x: hidden !important;
  box-sizing: border-box !important;
}

:deep(.vditor-reset) {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  overflow-x: hidden !important;
  box-sizing: border-box !important;
}

:deep(pre) {
  max-width: 100% !important;
  overflow-x: auto !important;
  white-space: pre-wrap !important;
  word-wrap: break-word !important;
}

:deep(img) {
  max-width: 100% !important;
  height: auto !important;
}

:deep(table) {
  max-width: 100% !important;
  display: block !important;
  overflow-x: auto !important;
}
</style>
