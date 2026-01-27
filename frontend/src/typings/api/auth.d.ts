declare namespace Api {
  namespace Auth {
    /** 用户类型 */
    type UserType = 'STUDENT' | 'TEACHER' | 'ADMIN';

    /** 登录请求 */
    interface LoginRequest {
      username: string;
      password: string;
      userType: UserType;
    }

    /** 学生注册请求 */
    interface StudentRegisterRequest {
      username: string;
      password: string;
      realName: string;
      email: string;
      phone: string;
      studentNo: string;
      major: string;
      grade: string;
      college: string;
      className?: string;
    }

    /** 教师注册请求 */
    interface TeacherRegisterRequest {
      username: string;
      password: string;
      realName: string;
      email: string;
      phone: string;
      teacherId: string;
      department: string;
      title: string;
    }

    /** 用户信息 */
    interface UserInfo {
      id: number;
      userId?: number; // 兼容旧代码
      username: string;
      userName?: string; // 兼容旧代码
      realName: string;
      userType: UserType;
      email?: string;
      phone?: string;
      permissions: string[];
      roles: string[];
      buttons: string[]; // 按钮权限（必填）
      lastLoginTime?: string;
      studentInfo?: StudentInfo;
      teacherInfo?: TeacherInfo;
    }

    /** 学生信息 */
    interface StudentInfo {
      studentNo: string;
      grade: string;
      major: string;
      college: string;
      className?: string;
      emergencyContact?: string;
      emergencyPhone?: string;
    }

    /** 教师信息 */
    interface TeacherInfo {
      teacherNo: string;
      title?: string;
      department?: string;
      specialization?: string;
      consultationAreas?: string;
      isCounselor: boolean;
    }

    /** 登录响应 */
    interface LoginResponse {
      token: string;
      refreshToken: string;
      userInfo: UserInfo;
      expiresIn: number;
    }

    /** 登录Token（兼容旧代码） */
    interface LoginToken {
      token: string;
      refreshToken: string;
    }

    /** 刷新token请求 */
    interface RefreshTokenRequest {
      refreshToken: string;
    }
  }
}
