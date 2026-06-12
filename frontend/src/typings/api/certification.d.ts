declare namespace Api {
  namespace Certification {
    /** 认证申请请求 */
    interface ApplyRequest {
      certificationType: 'COUNSELOR' | 'QUALIFICATION';
      certificateName: string;
      certificateNo?: string;
      issuingAuthority?: string;
      issueDate?: string;
      expiryDate?: string;
      certificateImage: string;
      idCardFront?: string;
      idCardBack?: string;
      additionalMaterials?: string[];
      applicationReason?: string;
    }

    /** 审核请求 */
    interface ReviewRequest {
      certificationId: number;
      approved: boolean;
      reviewComment?: string;
    }

    /** 认证申请VO */
    interface CertificationVO {
      id: number;
      teacherId: number;
      userId: number;
      teacherNo: string;
      teacherName: string;
      department: string;
      certificationType: string;
      certificationTypeText: string;
      certificateName: string;
      certificateNo: string;
      issuingAuthority: string;
      issueDate: string;
      expiryDate: string;
      certificateImage: string;
      idCardFront: string;
      idCardBack: string;
      additionalMaterials: string[];
      applicationReason: string;
      status: string;
      statusText: string;
      reviewerId: number;
      reviewerName: string;
      reviewTime: string;
      reviewComment: string;
      createdTime: string;
    }
  }
}
