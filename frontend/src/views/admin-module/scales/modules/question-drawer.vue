<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { request } from '@/service/request';

interface Question {
  id?: number;
  scaleId: number;
  questionNo: number;
  content: string;
  questionType: string;
  options: string;
  isReverse: boolean;
  isRequired: boolean;
  dimensionId?: number;
}

interface Props {
  visible: boolean;
  scaleId: number | null;
  scaleName: string;
  apiPrefix?: string; // 支持 '/admin/scales' 或 '/teacher/scales'
}

const props = withDefaults(defineProps<Props>(), {
  apiPrefix: '/admin/scales'
});
const emit = defineEmits<{
  'update:visible': [value: boolean];
}>();

const drawerVisible = computed({
  get: () => props.visible,
  set: val => emit('update:visible', val)
});

const loading = ref(false);
const questions = ref<Question[]>([]);

// 编辑题目弹窗
const editDialogVisible = ref(false);
const editingQuestion = ref<Question | null>(null);
const questionForm = ref<Question>({
  scaleId: 0,
  questionNo: 1,
  content: '',
  questionType: 'SINGLE_CHOICE',
  options: '',
  isReverse: false,
  isRequired: true
});

// 选项编辑
const optionsList = ref<{ label: string; value: number }[]>([]);

const questionTypes = [
  { label: '单选题', value: 'SINGLE_CHOICE' },
  { label: '多选题', value: 'MULTIPLE_CHOICE' },
  { label: '量表题', value: 'SCALE' },
  { label: '文本题', value: 'TEXT' }
];

watch(() => props.visible, async (val) => {
  if (val && props.scaleId) {
    await loadQuestions();
  }
});

async function loadQuestions() {
  if (!props.scaleId) return;
  loading.value = true;
  try {
    const { data, error } = await request<Question[]>({
      url: `${props.apiPrefix}/${props.scaleId}/questions`,
      method: 'get'
    });
    if (!error && data) {
      questions.value = data;
    }
  } finally {
    loading.value = false;
  }
}

function handleAdd() {
  editingQuestion.value = null;
  const maxNo = questions.value.length > 0 
    ? Math.max(...questions.value.map(q => q.questionNo)) 
    : 0;
  questionForm.value = {
    scaleId: props.scaleId!,
    questionNo: maxNo + 1,
    content: '',
    questionType: 'SINGLE_CHOICE',
    options: '',
    isReverse: false,
    isRequired: true
  };
  optionsList.value = [
    { label: '选项1', value: 1 },
    { label: '选项2', value: 2 },
    { label: '选项3', value: 3 },
    { label: '选项4', value: 4 }
  ];
  editDialogVisible.value = true;
}

function handleEdit(row: Question) {
  editingQuestion.value = row;
  questionForm.value = { ...row };
  try {
    optionsList.value = row.options ? JSON.parse(row.options) : [];
  } catch {
    optionsList.value = [];
  }
  editDialogVisible.value = true;
}

async function handleSave() {
  if (!questionForm.value.content) {
    ElMessage.warning('请输入题目内容');
    return;
  }
  
  // 转换选项为JSON
  if (questionForm.value.questionType !== 'TEXT') {
    questionForm.value.options = JSON.stringify(optionsList.value);
  }
  
  loading.value = true;
  try {
    if (editingQuestion.value?.id) {
      // 更新
      const { error } = await request({
        url: `${props.apiPrefix}/questions/${editingQuestion.value.id}`,
        method: 'put',
        data: questionForm.value
      });
      if (!error) {
        ElMessage.success('更新成功');
        editDialogVisible.value = false;
        loadQuestions();
      }
    } else {
      // 新增
      const { error } = await request({
        url: `${props.apiPrefix}/${props.scaleId}/questions`,
        method: 'post',
        data: questionForm.value
      });
      if (!error) {
        ElMessage.success('添加成功');
        editDialogVisible.value = false;
        loadQuestions();
      }
    }
  } finally {
    loading.value = false;
  }
}

async function handleDelete(row: Question) {
  try {
    await ElMessageBox.confirm('确定要删除该题目吗？', '提示', { type: 'warning' });
    const { error } = await request({
      url: `${props.apiPrefix}/questions/${row.id}`,
      method: 'delete'
    });
    if (!error) {
      ElMessage.success('删除成功');
      loadQuestions();
    }
  } catch {}
}

function addOption() {
  const maxValue = optionsList.value.length > 0 
    ? Math.max(...optionsList.value.map(o => o.value)) 
    : 0;
  optionsList.value.push({ label: `选项${optionsList.value.length + 1}`, value: maxValue + 1 });
}

function removeOption(index: number) {
  optionsList.value.splice(index, 1);
}

function getQuestionTypeText(type: string) {
  const item = questionTypes.find(t => t.value === type);
  return item?.label || type;
}

function parseOptions(optionsStr: string) {
  try {
    const opts = JSON.parse(optionsStr);
    return opts.map((o: any) => `${o.label}(${o.value}分)`).join('、');
  } catch {
    return optionsStr;
  }
}
</script>

<template>
  <ElDrawer v-model="drawerVisible" :title="`题目管理 - ${scaleName}`" size="70%">
    <div class="mb-4 flex justify-between items-center">
      <span class="text-gray-500">共 {{ questions.length }} 道题目</span>
      <ElButton type="primary" @click="handleAdd">
        <i class="i-carbon-add mr-1" />添加题目
      </ElButton>
    </div>
    
    <ElTable :data="questions" v-loading="loading" stripe border>
      <ElTableColumn prop="questionNo" label="题号" width="70" align="center" />
      <ElTableColumn prop="content" label="题目内容" min-width="250" show-overflow-tooltip />
      <ElTableColumn label="题型" width="100">
        <template #default="{ row }">
          <ElTag size="small">{{ getQuestionTypeText(row.questionType) }}</ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="选项" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          {{ parseOptions(row.options) }}
        </template>
      </ElTableColumn>
      <ElTableColumn label="反向计分" width="90" align="center">
        <template #default="{ row }">
          <ElTag :type="row.isReverse ? 'warning' : 'info'" size="small">
            {{ row.isReverse ? '是' : '否' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <ElButton type="primary" link size="small" @click="handleEdit(row)">编辑</ElButton>
          <ElButton type="danger" link size="small" @click="handleDelete(row)">删除</ElButton>
        </template>
      </ElTableColumn>
    </ElTable>
    
    <!-- 编辑题目弹窗 -->
    <ElDialog v-model="editDialogVisible" :title="editingQuestion ? '编辑题目' : '添加题目'" width="650px" append-to-body>
      <ElForm :model="questionForm" label-width="100px">
        <ElFormItem label="题号" required>
          <ElInputNumber v-model="questionForm.questionNo" :min="1" />
        </ElFormItem>
        <ElFormItem label="题目内容" required>
          <ElInput v-model="questionForm.content" type="textarea" :rows="3" placeholder="请输入题目内容" />
        </ElFormItem>
        <ElFormItem label="题目类型">
          <ElSelect v-model="questionForm.questionType" style="width: 200px">
            <ElOption v-for="t in questionTypes" :key="t.value" :label="t.label" :value="t.value" />
          </ElSelect>
        </ElFormItem>
        
        <!-- 选项编辑（非文本题） -->
        <ElFormItem v-if="questionForm.questionType !== 'TEXT'" label="选项设置">
          <div class="w-full">
            <div v-for="(opt, index) in optionsList" :key="index" class="flex items-center gap-2 mb-2">
              <ElInput v-model="opt.label" placeholder="选项文字" style="width: 200px" />
              <span class="text-gray-500">分值:</span>
              <ElInputNumber v-model="opt.value" :min="0" :max="100" style="width: 100px" />
              <ElButton type="danger" link @click="removeOption(index)">
                <i class="i-carbon-trash-can" />
              </ElButton>
            </div>
            <ElButton type="primary" link @click="addOption">
              <i class="i-carbon-add mr-1" />添加选项
            </ElButton>
          </div>
        </ElFormItem>
        
        <ElFormItem label="设置">
          <ElCheckbox v-model="questionForm.isReverse">反向计分</ElCheckbox>
          <ElCheckbox v-model="questionForm.isRequired">必答题</ElCheckbox>
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="editDialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSave" :loading="loading">保存</ElButton>
      </template>
    </ElDialog>
  </ElDrawer>
</template>
