declare namespace Api {
  namespace Consultation {
    /** 咨询师 */
    interface Counselor {
      id: number;
      userId: number;
      name: string;
      teacherNo: string;
      title: string;
      department: string;
      specialization: string;
      consultationAreas: string;
      phone: string;
      email: string;
    }

    /** 咨询预约详情 */
    interface ConsultationDetail {
      id: number;
      studentId: number;
      studentUserId: number;
      studentNo: string;
      studentName: string;
      studentGrade: string;
      studentClassName: string;
      studentPhone: string;
      teacherId: number;
      teacherUserId: number;
      teacherName: string;
      teacherTitle: string;
      teacherDepartment: string;
      teacherSpecialization: string;
      appointmentTime: string;
      consultationType: string;
      consultationTypeText: string;
      status: string;
      statusText: string;
      studentDescription: string;
      teacherNotes: string;
      consultationRecord: string;
      interventionPlan: string;
      satisfactionRating: number;
      assessmentId: number;
      assessmentScaleName: string;
      assessmentRiskLevel: string;
      createdTime: string;
      updatedTime: string;
    }

    /** 预约请求 */
    interface AppointmentRequest {
      teacherId: number;
      appointmentTime: string;
      consultationType: string;
      description: string;
      assessmentId?: number;
    }

    /** 咨询记录请求 */
    interface ConsultationRecordRequest {
      consultationId: number;
      consultationRecord: string;
      interventionPlan?: string;
      teacherNotes?: string;
    }

    /** 咨询统计 */
    interface ConsultationStats {
      totalConsultations: number;
      pendingCount: number;
      confirmedCount: number;
      completedCount: number;
      cancelledCount: number;
      avgRating: number;
      thisMonthCount: number;
      thisWeekCount: number;
    }
  }
}
