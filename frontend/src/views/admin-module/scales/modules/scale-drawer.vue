<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchScaleDetail, createScale, updateScale } from '@/service/api';

defineOptions({ name: 'ScaleDrawer' });

interface Props {
  operateType: 'add' | 'edit';
  scaleId?: number | null;
}

interface Emits {
  (e: 'submitted'): void;
}

const props = defineProps<Props>();
const emit = defineEmits<Emits>();
const visible = defineModel<boolean>('visible', { default: false });

const loading = ref(false);
const formRef = ref();

const defaultForm = (): Api.Admin.ScaleRequest => ({
  name: '',
  code: '',
  category: 'EMOTION',
  description: '',
  instruction: '',
  applicablePopulation: '大学生',
  estimatedTime: 15,
  scoringMethod: '',
  interpretationGuide: '',
  riskThresholds: '{"low": 50, "medium": 70, "high": 90}',
  isActive: true,
  isPublic: true
});

const formData = ref<Api.Admin.ScaleRequest>(defaultForm());

const title = computed(() => (props.operateType === 'add' ? '新增量表' : '编辑量表'));

const categoryOptions = [
  { label: '情绪类', value: 'EMOTION' },
  { label: '压力类', value: 'STRESS' },
  { label: '人际关系', value: 'INTERPERSONAL' },
  { label: '学业类', value: 'ACADEMIC' },
  { label: '人格类', value: 'PERSONALITY' },
  { label: '其他', value: 'OTHER' }
];

const rules = {
  name: [{ required: true, message: '请输入量表名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入量表编码', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
};

watch(
  () => visible.value,
  async val => {
    if (val) {
      if (props.operateType === 'edit' && props.scaleId) {
        loading.value = true;
        const { data, error } = await fetchScaleDetail(props.scaleId);
        if (!error && data) {
          formData.value = {
            id: data.id,
            name: data.name,
            code: data.code,
            category: data.category,
            description: data.description || '',
            instruction: data.instruction || '',
            applicablePopulation: data.applicablePopulation || '',
            estimatedTime: data.estimatedTime,
            scoringMethod: data.scoringMethod || '',
            interpretationGuide: data.interpretationGuide || '',
            riskThresholds: data.riskThresholds || '',
            isActive: data.isActive,
            isPublic: data.isPublic
          };
        }
        loading.value = false;
      } else {
        formData.value = defaultForm();
      }
    }
  }
);

async function handleSubmit() {
  try {
    await formRef.value?.validate();
    loading.value = true;
    
    let error;
    if (props.operateType === 'add') {
      ({ error } = await createScale(formData.value));
    } else {
      ({ error } = await updateScale(props.scaleId!, formData.value));
    }
    
    if (!error) {
      ElMessage.success(props.operateType === 'add' ? '创建成功' : '更新成功');
      visible.value = false;
      emit('submitted');
    }
  } catch {
    // 验证失败
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <ElDrawer v-model="visible" :title="title" size="600px">
    <ElForm ref="formRef" v-loading="loading" :model="formData" :rules="rules" label-width="100px">
      <ElFormItem label="量表名称" prop="name">
        <ElInput v-model="formData.name" placeholder="请输入量表名称" />
      </ElFormItem>
      <ElFormItem label="量表编码" prop="code">
        <ElInput v-model="formData.code" placeholder="请输入量表编码" :disabled="operateType === 'edit'" />
      </ElFormItem>
      <ElFormItem label="分类" prop="category">
        <ElSelect v-model="formData.category" placeholder="请选择分类" class="w-full">
          <ElOption v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
        </ElSelect>
      </ElFormItem>
      <ElFormItem label="适用人群">
        <ElInput v-model="formData.applicablePopulation" placeholder="请输入适用人群" />
      </ElFormItem>
      <ElFormItem label="预估时长">
        <ElInputNumber v-model="formData.estimatedTime" :min="1" :max="120" />
        <span class="ml-8px">分钟</span>
      </ElFormItem>
      <ElFormItem label="量表描述">
        <ElInput v-model="formData.description" type="textarea" :rows="3" placeholder="请输入量表描述" />
      </ElFormItem>
      <ElFormItem label="测评说明">
        <ElInput v-model="formData.instruction" type="textarea" :rows="3" placeholder="请输入测评说明" />
      </ElFormItem>
      <ElFormItem label="计分方法">
        <ElInput v-model="formData.scoringMethod" type="textarea" :rows="2" placeholder="请输入计分方法" />
      </ElFormItem>
      <ElFormItem label="风险阈值">
        <ElInput v-model="formData.riskThresholds" type="textarea" :rows="2" placeholder='{"low": 50, "medium": 70, "high": 90}' />
      </ElFormItem>
      <ElFormItem label="结果解读">
        <ElInput v-model="formData.interpretationGuide" type="textarea" :rows="3" placeholder="请输入结果解读指南" />
      </ElFormItem>
      <ElFormItem label="启用状态">
        <ElSwitch v-model="formData.isActive" active-text="启用" inactive-text="禁用" />
      </ElFormItem>
      <ElFormItem label="对学生开放">
        <ElSwitch v-model="formData.isPublic" active-text="开放" inactive-text="关闭" />
      </ElFormItem>
    </ElForm>
    <template #footer>
      <ElButton @click="visible = false">取消</ElButton>
      <ElButton type="primary" :loading="loading" @click="handleSubmit">确定</ElButton>
    </template>
  </ElDrawer>
</template>
