declare namespace Api {
  namespace User {
    /** 用户个人信息 */
    interface UserProfile {
      id: number;
      username: string;
      realName: string;
      userType: Auth.UserType;
      email?: string;
      phone?: string;
      gender?: string;
      lastLoginTime?: string;
      createdTime?: string;
      studentInfo?: StudentProfile;
      teacherInfo?: TeacherProfile;
    }

    /** 学生详细信息 */
    interface StudentProfile {
      studentNo: string;
      gender?: string;
      grade?: string;
      major?: string;
      college?: string;
      className?: string;
      emergencyContact?: string;
      emergencyPhone?: string;
      emergencyRelation?: string;
    }

    /** 教师详细信息 */
    interface TeacherProfile {
      teacherNo: string;
      title?: string;
      department?: string;
      specialization?: string;
      consultationAreas?: string;
      isCounselor?: boolean;
    }

    /** 更新个人信息请求 */
    interface UserProfileRequest {
      realName?: string;
      email?: string;
      phone?: string;
      gender?: string;
      // 学生字段
      studentNo?: string;
      grade?: string;
      major?: string;
      college?: string;
      className?: string;
      emergencyContact?: string;
      emergencyPhone?: string;
      emergencyRelation?: string;
      // 教师字段
      teacherNo?: string;
      title?: string;
      department?: string;
      specialization?: string;
      consultationAreas?: string;
    }

    /** 修改密码请求 */
    interface ChangePasswordRequest {
      oldPassword: string;
      newPassword: string;
      confirmPassword: string;
    }

    /** 测评历史 */
    interface AssessmentHistory {
      id: number;
      scaleId: number;
      scaleName: string;
      scaleDescription?: string;
      startTime?: string;
      completeTime?: string;
      totalScore?: number;
      riskLevel?: 'LOW' | 'MEDIUM' | 'HIGH';
      riskLevelText?: string;
      status: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED' | 'EXPIRED';
      statusText?: string;
    }

    /** 干预记录 */
    interface InterventionRecord {
      id: number;
      interventionTime: string;
      type: string;
      counselorName: string;
      duration: number;
      topic: string;
      summary?: string;
      status: string;
    }
  }
}
