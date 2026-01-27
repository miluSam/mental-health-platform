declare namespace Api {
  namespace Student {
    /** 量表基础信息 */
    interface Scale {
      id: number;
      name: string;
      code?: string;
      description?: string;
      category?: string;
      questionCount?: number;
      estimatedMinutes?: number;
      isPublic?: boolean;
      isActive?: boolean;
      isRecommended?: boolean;
      instruction?: string;
      resultInterpretation?: string;
      targetAudience?: string;
    }

    /** 量表详情 */
    interface ScaleDetail {
      id: number;
      name: string;
      description?: string;
      category?: string;
      questionCount: number;
      estimatedMinutes?: number;
      instructions?: string;
      resultExplanation?: string;
      isPublic: boolean;
      isActive: boolean;
      isRecommended?: boolean;
      dimensions?: ScaleDimension[];
    }

    /** 量表维度 */
    interface ScaleDimension {
      id: number;
      name: string;
      description?: string;
      minScore?: number;
      maxScore?: number;
    }

    /** 测评详情 */
    interface AssessmentDetail {
      id: number;
      scaleId: number;
      scaleName?: string;
      scaleDescription?: string;
      status: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED' | 'EXPIRED';
      statusText?: string;
      startTime?: string;
      completeTime?: string;
      totalScore?: number;
      riskLevel?: 'LOW' | 'MEDIUM' | 'HIGH';
      riskLevelText?: string;
      totalQuestions: number;
      answeredQuestions: number;
      progress: number;
      questions?: AssessmentQuestion[];
      answers?: SavedAnswer[];
      savedAnswers?: SavedAnswer[];
    }

    /** 测评题目 */
    interface AssessmentQuestion {
      id: number;
      orderNum: number;
      content: string;
      questionType: string;
      options?: string;
      dimensionId?: number;
      dimensionName?: string;
      isRequired?: boolean;
    }

    /** 已保存的答案 */
    interface SavedAnswer {
      questionId: number;
      answer?: string;
      selectedOption?: number;
      textAnswer?: string;
      score?: number;
    }

    /** 开始测评请求 */
    interface StartAssessmentRequest {
      scaleId: number;
    }

    /** 提交答案请求 */
    interface SubmitAnswerRequest {
      assessmentId: number;
      answers: AnswerItem[];
      isComplete?: boolean;
    }

    /** 答案项 */
    interface AnswerItem {
      questionId: number;
      selectedOption?: number;
      textAnswer?: string;
      answer?: string;
      score?: number;
    }
  }
}
