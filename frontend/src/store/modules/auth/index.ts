import { computed, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import { defineStore } from 'pinia';
import { useLoading } from '@sa/hooks';
import { fetchLogin, fetchLogout, fetchRegisterStudent, fetchRegisterTeacher } from '@/service/api/auth';
import { useRouterPush } from '@/hooks/common/router';
import { localStg } from '@/utils/storage';
import { SetupStoreId } from '@/enum';
import { $t } from '@/locales';
import { useRouteStore } from '../route';
import { useTabStore } from '../tab';
import { clearAuthStorage, getToken, getUserInfo } from './shared';

export const useAuthStore = defineStore(SetupStoreId.Auth, () => {
  const route = useRoute();
  const routeStore = useRouteStore();
  const tabStore = useTabStore();
  const { toLogin, redirectFromLogin } = useRouterPush(false);
  const { loading: loginLoading, startLoading, endLoading } = useLoading();

  const token = ref(getToken());

  // 从 localStorage 恢复用户信息
  const savedUserInfo = getUserInfo();
  const userInfo: Api.Auth.UserInfo = reactive(
    savedUserInfo || {
      id: 0,
      userId: 0,
      username: '',
      userName: '',
      realName: '',
      userType: 'STUDENT',
      email: '',
      phone: '',
      permissions: [],
      roles: [],
      buttons: [],
      lastLoginTime: '',
      studentInfo: undefined,
      teacherInfo: undefined
    }
  );

  /** is super role in static route */
  const isStaticSuper = computed(() => {
    return userInfo.userType === 'ADMIN';
  });

  /** Is login */
  const isLogin = computed(() => Boolean(token.value));

  /** Reset auth store */
  async function resetStore() {
    // 防止重复调用
    if (!token.value && !localStg.get('token')) {
      return;
    }
    
    recordUserId();

    clearAuthStorage();

    // 重置状态
    token.value = '';
    Object.assign(userInfo, {
      id: 0,
      userId: 0,
      username: '',
      userName: '',
      realName: '',
      userType: 'STUDENT',
      email: '',
      phone: '',
      permissions: [],
      roles: [],
      buttons: [],
      lastLoginTime: '',
      studentInfo: undefined,
      teacherInfo: undefined
    });

    tabStore.cacheTabs();
    routeStore.resetStore();
    
    // 跳转到登录页
    if (!route.meta.constant) {
      await toLogin();
    }
  }

  /** Record the user ID of the previous login session */
  function recordUserId() {
    if (!userInfo.id) {
      return;
    }

    localStg.set('lastLoginUserId', String(userInfo.id));
  }

  /**
   * Check if current login user is different from previous login user
   */
  function checkTabClear(): boolean {
    if (!userInfo.id) {
      return false;
    }

    const lastLoginUserId = localStg.get('lastLoginUserId');

    if (lastLoginUserId !== String(userInfo.id)) {
      localStg.remove('globalTabs');
      tabStore.clearTabs();

      return true;
    }

    return false;
  }

  /**
   * Login
   */
  async function login(loginData: Api.Auth.LoginRequest, redirect = true) {
    startLoading();

    try {
      const result = await fetchLogin(loginData);

      // result 已经是 LoginResponse 对象（经过 transform 处理）
      // flatRequest 返回 { data, error } 格式
      const loginResponse = result?.data || result;

      if (loginResponse && loginResponse.token) {
        const pass = await loginByToken(loginResponse);

        if (pass) {
          const isClear = checkTabClear();
          let needRedirect = redirect;

          if (isClear) {
            needRedirect = false;
          }

          await redirectFromLogin(needRedirect);

          window.$notification?.success({
            title: $t('page.login.common.loginSuccess'),
            message: $t('page.login.common.welcomeBack', { userName: userInfo.realName }),
            duration: 4500
          });
        }
      } else {
        window.$message?.error('登录失败：未收到服务器响应');
      }
    } catch (e) {
      console.error('登录失败', e);
      window.$message?.error('登录失败，请检查用户名和密码');
      resetStore();
    }

    endLoading();
  }

  async function loginByToken(loginResponse: Api.Auth.LoginResponse) {
    // 验证返回数据
    if (!loginResponse) {
      window.$message?.error('登录失败：服务器返回数据为空');
      return false;
    }

    if (!loginResponse.token) {
      window.$message?.error('登录失败：未获取到token');
      return false;
    }

    if (!loginResponse.userInfo) {
      window.$message?.error('登录失败：未获取到用户信息');
      return false;
    }

    // 存储token
    localStg.set('token', loginResponse.token);
    localStg.set('refreshToken', loginResponse.refreshToken);

    // 更新用户信息，并根据userType生成roles，添加兼容字段
    const userInfoWithRoles = {
      ...loginResponse.userInfo,
      userId: loginResponse.userInfo.id, // 兼容旧代码
      userName: loginResponse.userInfo.username, // 兼容旧代码
      roles: [loginResponse.userInfo.userType], // 将userType作为role
      buttons: [] // 初始化按钮权限
    };

    // 保存用户信息到 localStorage
    localStg.set('userInfo', userInfoWithRoles);

    Object.assign(userInfo, userInfoWithRoles);
    token.value = loginResponse.token;

    return true;
  }

  /**
   * 学生注册
   */
  async function registerStudent(registerData: Api.Auth.StudentRegisterRequest) {
    try {
      await fetchRegisterStudent(registerData);
      window.$message?.success('注册成功，请登录');
      return true;
    } catch {
      return false;
    }
  }

  /**
   * 教师注册
   */
  async function registerTeacher(registerData: Api.Auth.TeacherRegisterRequest) {
    try {
      await fetchRegisterTeacher(registerData);
      window.$message?.success('注册成功，请登录');
      return true;
    } catch {
      return false;
    }
  }

  /**
   * 登出
   */
  async function logout() {
    try {
      await fetchLogout();
    } catch {
      // 忽略登出错误
    } finally {
      resetStore();
    }
  }

  async function initUserInfo() {
    const hasToken = getToken();
    const savedUserInfo = getUserInfo();

    if (hasToken && savedUserInfo) {
      // 如果有 token 和用户信息，恢复登录状态
      Object.assign(userInfo, savedUserInfo);
      token.value = hasToken;
    } else if (hasToken && !savedUserInfo) {
      // 如果有 token 但没有用户信息，清除登录状态
      resetStore();
    }
  }

  return {
    token,
    userInfo,
    isStaticSuper,
    isLogin,
    loginLoading,
    resetStore,
    login,
    registerStudent,
    registerTeacher,
    logout,
    initUserInfo
  };
});
