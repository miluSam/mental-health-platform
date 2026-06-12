<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  fetchAssessmentDetail, 
  saveAssessmentAnswers, 
  submitAssessment 
} from '@/service/api/student';

defineOptions({ name: 'AssessmentTake' });

const route = useRoute();
const router = useRouter();
const assessmentId = computed(() => Number(route.params.id));

const loading = ref(false);
const submitting = ref(false);
const assessment = ref<Api.Student.AssessmentDetail | null>(null);
const currentIndex = ref(0);
const answers = ref<Record<number, number | number[] | string>>({});
const isSaving = ref(false);
const isTransitioning = ref(false);
const showNavDrawer = ref(false);

// 自动保存定时器
let autoSaveTimer: ReturnType<typeof setInterval> | null = null;

const currentQuestion = computed(() => {
  if (!assessment.value?.questions) return null;
  return assessment.value.questions[currentIndex.value];
});

const progress = computed(() => {
  if (!assessment.value?.questions?.length) return 0;
  const answered = Object.keys(answers.value).length;
  return Math.round((answered / assessment.value.questions.length) * 100);
});

const canSubmit = computed(() => {
  if (!assessment.value?.questions) return false;
  const requiredQuestions = assessment.value.questions.filter(q => q.isRequired !== false);
  return requiredQuestions.every(q => answers.value[q.id] !== undefined);
});

const isLastQuestion = computed(() => {
  if (!assessment.value?.questions) return true;
  return currentIndex.value >= assessment.value.questions.length - 1;
});

async function loadAssessment() {
  loading.value = true;
  try {
    const { data, error } = await fetchAssessmentDetail(assessmentId.value);
    if (!error && data) {
      assessment.value = data;
      if (data.savedAnswers) {
        data.savedAnswers.forEach((ans: any) => {
          const answerValue = parseInt(ans.answer);
          if (!isNaN(answerValue)) {
            answers.value[ans.questionId] = answerValue;
          } else {
            answers.value[ans.questionId] = ans.answer;
          }
        });
      }
    } else {
      ElMessage.error('加载测评失败');
      router.back();
    }
  } finally {
    loading.value = false;
  }
}

function selectOption(questionId: number, optionValue: number) {
  answers.value[questionId] = optionValue;
  // 选择后自动跳转下一题
  if (!isLastQuestion.value) {
    setTimeout(() => {
      goToNextWithAnimation();
    }, 400);
  }
}

function goToNextWithAnimation() {
  if (isTransitioning.value || isLastQuestion.value) return;
  isTransitioning.value = true;
  currentIndex.value++;
  setTimeout(() => {
    isTransitioning.value = false;
  }, 300);
}

function goToPrevWithAnimation() {
  if (isTransitioning.value || currentIndex.value === 0) return;
  isTransitioning.value = true;
  currentIndex.value--;
  setTimeout(() => {
    isTransitioning.value = false;
  }, 300);
}

function goToQuestion(index: number) {
  if (isTransitioning.value || index === currentIndex.value) return;
  isTransitioning.value = true;
  currentIndex.value = index;
  showNavDrawer.value = false;
  setTimeout(() => {
    isTransitioning.value = false;
  }, 300);
}

async function saveProgress() {
  if (isSaving.value) return;
  if (!assessment.value || !assessmentId.value || Object.keys(answers.value).length === 0) return;
  
  isSaving.value = true;
  try {
    const answerList = Object.entries(answers.value).map(([questionId, value]) => ({
      questionId: Number(questionId),
      answer: String(value),
      score: typeof value === 'number' ? value : undefined
    }));
    
    await saveAssessmentAnswers({
      assessmentId: assessmentId.value,
      answers: answerList
    });
  } catch (error) {
    console.error('自动保存失败:', error);
  } finally {
    isSaving.value = false;
  }
}

async function handleSubmit() {
  if (!canSubmit.value) {
    ElMessage.warning('请完成所有必答题目');
    return;
  }
  
  try {
    await ElMessageBox.confirm('确定要提交测评吗？提交后将无法修改答案。', '提交确认', {
      confirmButtonText: '确定提交',
      cancelButtonText: '继续答题',
      type: 'warning'
    });
    
    submitting.value = true;
    await saveProgress();
    
    const { data, error } = await submitAssessment(assessmentId.value);
    if (!error && data) {
      ElMessage.success('测评提交成功');
      
      // 检查是否高风险，弹出咨询预约提示
      if (data.riskLevel === 'HIGH') {
        try {
          await ElMessageBox.confirm(
            '根据您的测评结果，建议您预约心理咨询师进行专业咨询。\n\n我们的心理咨询师将为您提供专业的心理支持和帮助。',
            '温馨提示',
            {
              confirmButtonText: '立即预约',
              cancelButtonText: '稍后再说',
              type: 'warning',
              distinguishCancelAndClose: true
            }
          );
          // 用户点击立即预约，跳转到预约页面
          router.push('/student-module/appointments');
        } catch {
          // 用户点击稍后再说或关闭，跳转到报告页面
          router.push(`/student-module/reports?id=${assessmentId.value}`);
        }
      } else {
        router.push(`/student-module/reports?id=${assessmentId.value}`);
      }
    }
  } catch {
    // 用户取消
  } finally {
    submitting.value = false;
  }
}

function handleExit() {
  ElMessageBox.confirm('确定要退出吗？当前进度已自动保存，可以稍后继续。', '退出测评', {
    confirmButtonText: '退出',
    cancelButtonText: '继续答题',
    type: 'info'
  }).then(async () => {
    await saveProgress();
    router.push('/public-module/scales');
  }).catch(() => {});
}

function parseOptions(optionsStr: string) {
  try {
    return JSON.parse(optionsStr);
  } catch {
    return [];
  }
}

onMounted(() => {
  loadAssessment();
  autoSaveTimer = setInterval(saveProgress, 60000);
});

onBeforeUnmount(() => {
  if (autoSaveTimer) {
    clearInterval(autoSaveTimer);
    autoSaveTimer = null;
  }
  saveProgress();
});
</script>

<template>
  <div class="assessment-container" v-loading="loading">
    <!-- 顶部信息栏 -->
    <div class="assessment-header">
      <div class="header-left">
        <ElButton class="nav-toggle" text @click="showNavDrawer = true">
          <i class="i-carbon-list text-xl" />
        </ElButton>
        <h2 class="scale-name">{{ assessment?.scaleName }}</h2>
      </div>
      <div class="header-right">
        <div class="progress-info">
          <ElProgress 
            type="circle" 
            :percentage="progress" 
            :width="40" 
            :stroke-width="4"
            class="progress-circle"
          />
          <span class="progress-text">{{ Object.keys(answers).length }}/{{ assessment?.questions?.length || 0 }}</span>
        </div>
        <ElButton size="small" @click="handleExit">退出</ElButton>
      </div>
    </div>
    
    <div class="assessment-body">
      <!-- 左侧题目导航 - PC端 -->
      <div class="question-nav pc-nav">
        <div class="nav-header">
          <span class="nav-title">答题卡</span>
          <span class="nav-stats">{{ Object.keys(answers).length }}/{{ assessment?.questions?.length || 0 }}</span>
        </div>
        <div class="nav-grid-wrapper">
          <div class="nav-grid">
            <div 
              v-for="(q, index) in assessment?.questions" 
              :key="q.id"
              class="nav-item"
              :class="{ 
                active: currentIndex === index,
                answered: answers[q.id] !== undefined
              }"
              @click="goToQuestion(index)"
            >
              {{ index + 1 }}
            </div>
          </div>
        </div>
        <div class="nav-legend">
          <span class="legend-item"><i class="dot answered"></i>已答</span>
          <span class="legend-item"><i class="dot"></i>未答</span>
        </div>
      </div>
      
      <!-- 右侧答题区 -->
      <div class="question-area">
        <Transition name="slide-fade" mode="out-in">
          <div v-if="currentQuestion" :key="currentIndex" class="question-card">
            <div class="question-header">
              <span class="question-no">{{ currentIndex + 1 }} / {{ assessment?.questions?.length }}</span>
              <ElTag v-if="currentQuestion.isRequired !== false" type="danger" size="small">必答</ElTag>
            </div>
            
            <div class="question-content">{{ currentQuestion.content }}</div>
            
            <!-- 选项 -->
            <div class="options-list">
              <div 
                v-for="(opt, optIndex) in parseOptions(currentQuestion.options || '')" 
                :key="opt.value"
                class="option-item"
                :class="{ selected: answers[currentQuestion.id] === opt.value }"
                @click="selectOption(currentQuestion.id, opt.value)"
              >
                <div class="option-index">{{ String.fromCharCode(65 + Number(optIndex)) }}</div>
                <span class="option-label">{{ opt.label }}</span>
                <Transition name="check-pop">
                  <div class="option-check" v-if="answers[currentQuestion.id] === opt.value">
                    <i class="i-carbon-checkmark" />
                  </div>
                </Transition>
              </div>
            </div>
          </div>
        </Transition>
        
        <!-- 底部操作栏 -->
        <div class="question-actions">
          <ElButton 
            :disabled="currentIndex === 0 || isTransitioning" 
            @click="goToPrevWithAnimation"
          >
            <i class="i-carbon-arrow-left" />
            <span class="btn-text">上一题</span>
          </ElButton>
          
          <div class="action-center">
            <span class="tip-text" v-if="!isLastQuestion">选择后自动下一题</span>
            <span class="tip-text success" v-else-if="canSubmit">已完成，可提交</span>
          </div>
          
          <ElButton 
            v-if="!isLastQuestion"
            type="primary" 
            :disabled="isTransitioning"
            @click="goToNextWithAnimation"
          >
            <span class="btn-text">下一题</span>
            <i class="i-carbon-arrow-right" />
          </ElButton>
          <ElButton 
            v-else
            type="success" 
            :disabled="!canSubmit"
            :loading="submitting"
            @click="handleSubmit"
          >
            <i class="i-carbon-checkmark" />
            <span class="btn-text">提交</span>
          </ElButton>
        </div>
      </div>
    </div>
    
    <!-- 移动端题目导航抽屉 -->
    <ElDrawer 
      v-model="showNavDrawer" 
      title="答题卡" 
      direction="ltr" 
      size="280px"
      :with-header="true"
    >
      <div class="mobile-nav">
        <div class="mobile-nav-stats">
          已完成 <strong>{{ Object.keys(answers).length }}</strong> / {{ assessment?.questions?.length || 0 }} 题
        </div>
        <div class="mobile-nav-grid">
          <div 
            v-for="(q, index) in assessment?.questions" 
            :key="q.id"
            class="nav-item"
            :class="{ 
              active: currentIndex === index,
              answered: answers[q.id] !== undefined
            }"
            @click="goToQuestion(index)"
          >
            {{ index + 1 }}
          </div>
        </div>
        <div class="mobile-nav-legend">
          <span><i class="dot answered"></i>已答</span>
          <span><i class="dot"></i>未答</span>
          <span><i class="dot active"></i>当前</span>
        </div>
      </div>
    </ElDrawer>
  </div>
</template>

<style scoped>
.assessment-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f4f8 0%, #e2e8f0 100%);
}

/* 顶部栏 */
.assessment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: white;
  box-shadow: 0 1px 8px rgba(0,0,0,0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.nav-toggle {
  display: none;
}

.scale-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-text {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

/* 主体区域 */
.assessment-body {
  display: flex;
  gap: 20px;
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
}

/* PC端题目导航 */
.question-nav.pc-nav {
  width: 200px;
  flex-shrink: 0;
  background: white;
  border-radius: 16px;
  padding: 16px;
  height: fit-content;
  position: sticky;
  top: 76px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.nav-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.nav-title {
  font-weight: 600;
  font-size: 14px;
  color: #334155;
}

.nav-stats {
  font-size: 12px;
  color: #94a3b8;
  background: #f8fafc;
  padding: 2px 8px;
  border-radius: 10px;
}

.nav-grid-wrapper {
  margin-bottom: 12px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 6px;
}

.nav-item {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  background: #f8fafc;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.2s;
  color: #64748b;
}

.nav-item:hover {
  background: #e2e8f0;
  transform: scale(1.08);
}

.nav-item.active {
  background: #3b82f6;
  color: white;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.35);
}

.nav-item.answered {
  background: #22c55e;
  color: white;
}

.nav-item.answered.active {
  background: #3b82f6;
}

.nav-legend {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #94a3b8;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 4px;
  background: #f1f5f9;
}

.dot.answered { background: #22c55e; }
.dot.active { background: #3b82f6; }

/* 答题区 */
.question-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.question-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  flex: 1;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.question-no {
  font-size: 14px;
  font-weight: 600;
  color: #3b82f6;
  background: #eff6ff;
  padding: 4px 12px;
  border-radius: 20px;
}

.question-content {
  font-size: 16px;
  line-height: 1.75;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 12px;
  color: #1e293b;
  border-left: 4px solid #3b82f6;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
}

.option-item:hover {
  border-color: #3b82f6;
  background: #f8fafc;
}

.option-item:active {
  transform: scale(0.98);
}

.option-item.selected {
  border-color: #3b82f6;
  background: #eff6ff;
}

.option-index {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f1f5f9;
  font-weight: 600;
  font-size: 14px;
  color: #64748b;
  flex-shrink: 0;
  transition: all 0.2s;
}

.option-item.selected .option-index {
  background: #3b82f6;
  color: white;
}

.option-label {
  font-size: 15px;
  flex: 1;
  color: #334155;
  line-height: 1.5;
}

.option-check {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #22c55e;
  color: white;
  font-size: 14px;
  flex-shrink: 0;
}

/* 底部操作栏 */
.question-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: white;
  border-radius: 16px;
  margin-top: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.action-center {
  flex: 1;
  text-align: center;
}

.tip-text {
  font-size: 12px;
  color: #94a3b8;
}

.tip-text.success {
  color: #22c55e;
  font-weight: 500;
}

/* 移动端导航抽屉 */
.mobile-nav {
  padding: 0 8px;
}

.mobile-nav-stats {
  text-align: center;
  padding: 12px;
  background: #f8fafc;
  border-radius: 12px;
  margin-bottom: 16px;
  color: #64748b;
  font-size: 14px;
}

.mobile-nav-stats strong {
  color: #3b82f6;
  font-size: 18px;
}

.mobile-nav-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  margin-bottom: 16px;
}

.mobile-nav-grid .nav-item {
  height: 44px;
  font-size: 14px;
}

.mobile-nav-legend {
  display: flex;
  justify-content: center;
  gap: 16px;
  font-size: 12px;
  color: #94a3b8;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.mobile-nav-legend .dot {
  width: 14px;
  height: 14px;
  display: inline-block;
  vertical-align: middle;
  margin-right: 4px;
  border-radius: 4px;
  background: #f1f5f9;
}

.mobile-nav-legend .dot.answered { background: #22c55e; }
.mobile-nav-legend .dot.active { background: #3b82f6; }

/* 动画 */
.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s ease-in;
}

.slide-fade-enter-from {
  transform: translateX(30px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateX(-30px);
  opacity: 0;
}

.check-pop-enter-active {
  animation: check-pop 0.3s ease-out;
}

@keyframes check-pop {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .assessment-header {
    padding: 10px 12px;
  }
  
  .nav-toggle {
    display: flex;
  }
  
  .scale-name {
    font-size: 14px;
    max-width: 150px;
  }
  
  .assessment-body {
    padding: 12px;
    gap: 12px;
  }
  
  .question-nav.pc-nav {
    display: none;
  }
  
  .question-card {
    padding: 16px;
    border-radius: 12px;
  }
  
  .question-content {
    font-size: 15px;
    padding: 12px 14px;
    margin-bottom: 16px;
  }
  
  .options-list {
    gap: 8px;
  }
  
  .option-item {
    padding: 12px 14px;
    gap: 12px;
  }
  
  .option-index {
    width: 28px;
    height: 28px;
    font-size: 13px;
  }
  
  .option-label {
    font-size: 14px;
  }
  
  .option-check {
    width: 22px;
    height: 22px;
    font-size: 12px;
  }
  
  .question-actions {
    padding: 12px 14px;
    margin-top: 12px;
    border-radius: 12px;
  }
  
  .question-actions .btn-text {
    display: none;
  }
  
  .tip-text {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .scale-name {
    max-width: 120px;
  }
  
  .progress-circle {
    display: none;
  }
  
  .question-content {
    font-size: 14px;
    padding: 10px 12px;
  }
  
  .option-item {
    padding: 10px 12px;
  }
}
</style>
