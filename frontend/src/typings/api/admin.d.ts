declare namespace Api {
  namespace Admin {
    // ==================== 用户管理 ====================
    interface UserSearchParams {
      page?: number;
      size?: number;
      userType?: 'STUDENT' | 'TEACHER' | 'ADMIN';
      status?: 'ACTIVE' | 'INACTIVE' | 'LOCKED';
      keyword?: string;
    }

    interface UserVO {
      id: number;
      username: string;
      realName: string;
      userType: 'STUDENT' | 'TEACHER' | 'ADMIN';
      email: string;
      phone: string;
      status: 'ACTIVE' | 'INACTIVE' | 'LOCKED';
      lastLoginTime: string;
      createdTime: string;
      // 学生信息
      studentNo?: string;
      grade?: string;
      major?: string;
      college?: string;
      className?: string;
      // 教师信息
      teacherNo?: string;
      title?: string;
      department?: string;
      isCounselor?: boolean;
    }

    interface UserListResponse {
      total: number;
      pages: number;
      current: number;
      size: number;
      records: UserVO[];
    }

    // ==================== 量表管理 ====================
    interface ScaleSearchParams {
      page?: number;
      size?: number;
      category?: string;
      isPublic?: boolean;
      isActive?: boolean;
      keyword?: string;
    }

    interface ScaleVO {
      id: number;
      name: string;
      code: string;
      category: string;
      description: string;
      instruction: string;
      applicablePopulation: string;
      estimatedTime: number;
      totalQuestions: number;
      scoringMethod: string;
      interpretationGuide: string;
      riskThresholds: string;
      isActive: boolean;
      isPublic: boolean;
      createdBy: number;
      creatorName: string;
      createdTime: string;
      updatedTime: string;
      dimensions?: DimensionVO[];
      questions?: QuestionVO[];
      participantCount?: number;
      averageRating?: number;
    }

    interface DimensionVO {
      id: number;
      name: string;
      code: string;
      description: string;
      weight: number;
      sortOrder: number;
    }

    interface QuestionVO {
      id: number;
      questionNo: number;
      content: string;
      questionType: string;
      dimensionId: number;
      options: string;
      scoringRule: string;
      isReverse: boolean;
      isRequired: boolean;
    }

    interface ScaleListResponse {
      total: number;
      pages: number;
      current: number;
      size: number;
      records: ScaleVO[];
    }

    interface ScaleRequest {
      id?: number;
      name: string;
      code: string;
      category: string;
      description?: string;
      instruction?: string;
      applicablePopulation?: string;
      estimatedTime?: number;
      scoringMethod?: string;
      interpretationGuide?: string;
      riskThresholds?: string;
      isActive?: boolean;
      isPublic?: boolean;
      dimensions?: DimensionRequest[];
      questions?: QuestionRequest[];
    }

    interface DimensionRequest {
      id?: number;
      name: string;
      code: string;
      description?: string;
      weight?: number;
      sortOrder?: number;
    }

    interface QuestionRequest {
      id?: number;
      questionNo: number;
      content: string;
      questionType: string;
      dimensionCode?: string;
      options?: string;
      scoringRule?: string;
      isReverse?: boolean;
      isRequired?: boolean;
    }

    // ==================== 测评管理 ====================
    interface AssessmentStatsVO {
      totalParticipants: number;
      completedCount: number;
      completionRate: number;
      riskDistribution: Record<string, number>;
      scaleUsage: ScaleUsageVO[];
      gradeStats?: GradeStatsVO[];
      monthlyTrend?: MonthlyTrendVO[];
    }

    interface ScaleUsageVO {
      scaleName: string;
      count: number;
      percentage: number;
    }

    interface GradeStatsVO {
      grade: string;
      totalStudents: number;
      assessedCount: number;
      assessmentRate: number;
      riskDistribution: Record<string, number>;
    }

    interface MonthlyTrendVO {
      month: string;
      assessmentCount: number;
      averageScore: number;
    }

    // ==================== 系统管理 ====================
    interface SystemConfig {
      id: number;
      configKey: string;
      configValue: string;
      configType: 'STRING' | 'NUMBER' | 'BOOLEAN' | 'JSON';
      description: string;
      isSystem: boolean;
      createdTime: string;
      updatedTime: string;
    }

    interface SystemConfigRequest {
      configKey: string;
      configValue: string;
      configType?: 'STRING' | 'NUMBER' | 'BOOLEAN' | 'JSON';
      description?: string;
    }

    interface SystemMonitor {
      memory: {
        heapUsed: number;
        heapMax: number;
        nonHeapUsed: number;
      };
      runtime: {
        uptime: number;
        startTime: number;
        vmName: string;
        vmVersion: string;
      };
      system: {
        processors: number;
        osName: string;
        osVersion: string;
        javaVersion: string;
      };
    }

    // ==================== 数据管理 ====================
    interface OverallStatus {
      totalStudents: number;
      assessedStudents: number;
      coverageRate: number;
      riskDistribution: Record<string, number>;
      highRiskCount: number;
    }

    interface GradeRiskDistribution {
      gradeStats: Array<{
        grade: string;
        totalStudents: number;
        riskDistribution: Record<string, number>;
      }>;
    }

    interface MajorRiskDistribution {
      majorStats: Array<{
        major: string;
        totalStudents: number;
        riskDistribution: Record<string, number>;
      }>;
    }

    interface YearlyTrend {
      year: number;
      monthlyTrend: Array<{
        month: string;
        assessmentCount: number;
      }>;
    }

    interface SchoolReport {
      generatedTime: string;
      overallStatus: OverallStatus;
      gradeDistribution: GradeRiskDistribution;
      majorDistribution: MajorRiskDistribution;
      yearlyTrend: YearlyTrend;
    }
  }
}
