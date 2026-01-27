declare namespace Api {
  namespace Report {
    /** 维度得分 */
    interface DimensionScore {
      dimensionId: number;
      dimensionName: string;
      description: string;
      score: number;
      minScore: number;
      maxScore: number;
      level: string;
      levelText: string;
      percentage: number;
    }

    /** 资源推荐 */
    interface Resource {
      title: string;
      type: string;
      url?: string;
      description: string;
    }

    /** 报告详情 */
    interface ReportDetail {
      id: number;
      assessmentId: number;
      scaleId: number;
      scaleName: string;
      scaleCategory: string;
      completeTime: string;
      generatedTime: string;
      totalScore: number;
      riskLevel: string;
      riskLevelText: string;
      overallEvaluation: string;
      riskAnalysis: string;
      suggestions: string;
      dimensionScores: DimensionScore[];
      resources: Resource[];
      hasIntervention: boolean;
    }
  }
}
