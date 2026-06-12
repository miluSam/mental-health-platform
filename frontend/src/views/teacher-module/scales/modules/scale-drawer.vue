<script setup lang="ts">
import { ref, watch, computed, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchTeacherScaleDetail, createTeacherScale, updateTeacherScale } from '@/service/api/teacher';

defineOptions({ name: 'TeacherScaleDrawer' });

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

// 风险阈值单独管理
const riskThresholds = reactive({
  low: 50,
  medium: 70,
  high: 90
});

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
  riskThresholds: '',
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

function parseRiskThresholds(str: string) {
  try {
    const obj = JSON.parse(str);
    riskThresholds.low = obj.low ?? 50;
    riskThresholds.medium = obj.medium ?? 70;
    riskThresholds.high = obj.high ?? 90;
  } catch {
    riskThresholds.low = 50;
    riskThresholds.medium = 70;
    riskThresholds.high = 90;
  }
}

function buildRiskThresholds() {
  return JSON.stringify({
    low: riskThresholds.low,
    medium: riskThresholds.medium,
    high: riskThresholds.high
  });
}

watch(
  () => visible.value,
  async val => {
    if (val) {
      if (props.operateType === 'edit' && props.scaleId) {
        loading.value = true;
        const { data, error } = await fetchTeacherScaleDetail(props.scaleId);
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
          parseRiskThresholds(data.riskThresholds || '');
        }
        loading.value = false;
      } else {
        formData.value = defaultForm();
        riskThresholds.low = 50;
        riskThresholds.medium = 70;
        riskThresholds.high = 90;
      }
    }
  }
);

async function handleSubmit() {
  try {
    await formRef.value?.validate();
    
    // 验证阈值逻辑
    if (riskThresholds.low >= riskThresholds.medium || riskThresholds.medium >= riskThresholds.high) {
      ElMessage.warning('风险阈值设置不合理：应满足 低风险 < 中风险 < 高风险');
      return;
    }
    
    loading.value = true;
    
    // 构建风险阈值JSON
    formData.value.riskThresholds = buildRiskThresholds();
    
    let error;
    if (props.operateType === 'add') {
      ({ error } = await createTeacherScale(formData.value));
    } else {
      ({ error } = await updateTeacherScale(props.scaleId!, formData.value));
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
        <ElInput v-model="formData.code" placeholder="如：SDS、PHQ-9" :disabled="operateType === 'edit'" />
      </ElFormItem>
      <ElFormItem label="分类" prop="category">
        <ElSelect v-model="formData.category" placeholder="请选择分类" class="w-full">
          <ElOption v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
        </ElSelect>
      </ElFormItem>
      <ElFormItem label="适用人群">
        <ElInput v-model="formData.applicablePopulation" placeholder="如：大学生、成年人" />
      </ElFormItem>
      <ElFormItem label="预估时长">
        <ElInputNumber v-model="formData.estimatedTime" :min="1" :max="120" />
        <span class="ml-8px text-gray-500">分钟</span>
      </ElFormItem>
      <ElFormItem label="量表描述">
        <ElInput v-model="formData.description" type="textarea" :rows="2" placeholder="请输入量表描述" />
      </ElFormItem>
      <ElFormItem label="测评说明">
        <ElInput v-model="formData.instruction" type="textarea" :rows="2" placeholder="请输入测评说明（显示给学生）" />
      </ElFormItem>
      <ElFormItem label="计分方法">
        <ElInput v-model="formData.scoringMethod" type="textarea" :rows="2" placeholder="如：将所有题目得分相加" />
      </ElFormItem>
      
      <!-- 风险阈值配置 -->
      <ElFormItem label="风险阈值">
        <div class="risk-threshold-config">
          <ElAlert type="info" :closable="false" class="mb-12px">
            <template #title>
              <span class="text-12px">根据量表总分设置风险等级阈值，得分达到对应阈值即判定为该风险等级</span>
            </template>
          </ElAlert>
          <div class="threshold-inputs">
            <div class="threshold-item">
              <span class="threshold-label low">低风险</span>
              <span class="threshold-desc">得分 ≥</span>
              <ElInputNumber v-model="riskThresholds.low" :min="0" :max="999" size="small" />
            </div>
            <div class="threshold-item">
              <span class="threshold-label medium">中风险</span>
              <span class="threshold-desc">得分 ≥</span>
              <ElInputNumber v-model="riskThresholds.medium" :min="0" :max="999" size="small" />
            </div>
            <div class="threshold-item">
              <span class="threshold-label high">高风险</span>
              <span class="threshold-desc">得分 ≥</span>
              <ElInputNumber v-model="riskThresholds.high" :min="0" :max="999" size="small" />
            </div>
          </div>
          <div class="threshold-example">
            <span class="text-12px text-gray-400">
              示例：PHQ-9量表（0-27分）设置为 低:5 中:10 高:15，表示5-9分轻度、10-14分中度、15+重度
            </span>
          </div>
        </div>
      </ElFormItem>
      
      <ElFormItem label="结果解读">
        <ElInput v-model="formData.interpretationGuide" type="textarea" :rows="2" placeholder="请输入结果解读指南" />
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

<style scoped>
.risk-threshold-config {
  width: 100%;
}

.threshold-inputs {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.threshold-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.threshold-label {
  width: 60px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  text-align: center;
}

.threshold-label.low {
  background: #f0f9eb;
  color: #67c23a;
}

.threshold-label.medium {
  background: #fdf6ec;
  color: #e6a23c;
}

.threshold-label.high {
  background: #fef0f0;
  color: #f56c6c;
}

.threshold-desc {
  font-size: 13px;
  color: #606266;
}

.threshold-example {
  margin-top: 10px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
