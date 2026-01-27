declare namespace Api {
  namespace Teacher {
    /** 学生信息 */
    interface StudentInfo {
      id: number;
      userId: number;
      studentNo: string;
      name: string;
      gender: string;
      grade: string;
      major: string;
      college: string;
      className: string;
      phone: string;
      email: string;
      latestScaleName: string;
      latestAssessmentTime: string;
      latestScore: number;
      riskLevel: string;
      riskLevelText: string;
      isFocused: boolean;
      focusId: number;
      focusReason: string;
      focusDate: string;
      totalAssessments: number;
      highRiskCount: number;
    }

    /** 重点关注学生 */
    interface FocusStudent {
      id: number;
      focusId: number;
      userId: number;
      studentNo: string;
      name: string;
      gender: string;
      grade: string;
      major: string;
      className: string;
      phone: string;
      focusReason: string;
      focusDate: string;
      riskLevel: string;
      riskLevelText: string;
      interventionStatus: string;
      interventionStatusText: string;
      notes: string;
      latestScaleName: string;
      latestAssessmentTime: string;
      latestScore: number;
      followUpCount: number;
      lastFollowUpTime: string;
      followUpRecords: FollowUpRecord[];
    }

    /** 跟进记录 */
    interface FollowUpRecord {
      id: number;
      content: string;
      recordTime: string;
      recordBy: string;
    }

    /** 添加重点关注请求 */
    interface FocusStudentRequest {
      studentId: number;
      focusReason: string;
      riskLevel: string;
      notes?: string;
    }

    /** 跟进记录请求 */
    interface FollowUpRequest {
      focusStudentId: number;
      content: string;
      interventionStatus?: string;
    }

    /** 团体测评任务 */
    interface GroupTask {
      id: number;
      taskName: string;
      scaleId: number;
      scaleName: string;
      targetType: string;
      targetTypeText: string;
      targetCriteria: string;
      startTime: string;
      endTime: string;
      description: string;
      status: string;
      statusText: string;
      totalTarget: number;
      completedCount: number;
      completionRate: number;
      createdByName: string;
      createdTime: string;
      participants?: TaskParticipant[];
    }

    /** 任务参与者 */
    interface TaskParticipant {
      id: number;
      userId: number;
      studentNo: string;
      name: string;
      className: string;
      status: string;
      statusText: string;
      invitedTime: string;
      completedTime: string;
    }

    /** 创建团体任务请求 */
    interface GroupTaskRequest {
      taskName: string;
      scaleId: number;
      targetType: string;
      targetCriteria?: string;
      startTime: string;
      endTime: string;
      description?: string;
    }

    /** 群体统计数据 */
    interface GroupStats {
      totalParticipants: number;
      completedCount: number;
      completionRate: number;
      riskDistribution: {
        LOW: number;
        MEDIUM: number;
        HIGH: number;
      };
      gradeDistribution?: Record<string, { LOW: number; MEDIUM: number; HIGH: number }>;
      gradeStats?: Array<{
        grade: string;
        totalStudents: number;
        assessedCount: number;
        assessmentRate: number;
        riskDistribution: { LOW: number; MEDIUM: number; HIGH: number };
      }>;
    }
  }
}
