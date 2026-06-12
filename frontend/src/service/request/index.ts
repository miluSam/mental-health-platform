import type { AxiosResponse } from 'axios';
import { BACKEND_ERROR_CODE, createFlatRequest, createRequest } from '@sa/axios';
import { useAuthStore } from '@/store/modules/auth';
import { localStg } from '@/utils/storage';
import { getServiceBaseURL } from '@/utils/service';
import { $t } from '@/locales';
import { getAuthorization, handleExpiredRequest, showErrorMsg } from './shared';
import type { RequestInstanceState } from './type';

const isHttpProxy = import.meta.env.DEV && import.meta.env.VITE_HTTP_PROXY === 'Y';
const { baseURL, otherBaseURL } = getServiceBaseURL(import.meta.env, isHttpProxy);

// 防止重复处理401
let isLoggingOut = false;

export const request = createFlatRequest(
  {
    baseURL: import.meta.env.DEV ? 'http://localhost:8080/api' : baseURL,
    headers: {
      'Content-Type': 'application/json'
    }
  },
  {
    defaultState: {
      errMsgStack: [],
      refreshTokenPromise: null
    } as RequestInstanceState,
    transform(response: AxiosResponse<App.Service.Response<any>>) {
      return response.data.data;
    },
    async onRequest(config) {
      const Authorization = getAuthorization();
      if (Authorization) {
        Object.assign(config.headers, { Authorization });
      }

      return config;
    },
    isBackendSuccess(response) {
      // 当后端响应码为200时，表示请求成功
      return response.data.code === 200;
    },
    async onBackendFail(response, instance) {
      const authStore = useAuthStore();
      const responseCode = response.data.code;

      function handleLogout() {
        authStore.resetStore();
      }

      function logoutAndCleanup() {
        handleLogout();
        window.removeEventListener('beforeunload', handleLogout);

        request.state.errMsgStack = request.state.errMsgStack.filter(msg => msg !== response.data.message);
      }

      // 登出错误码
      const logoutCodes = [401, 10002, 10003];
      if (logoutCodes.includes(responseCode)) {
        // 防止重复处理
        if (isLoggingOut) {
          return null;
        }
        isLoggingOut = true;
        
        // 401 表示未认证，需要重新登录
        if (responseCode === 401) {
          window.$message?.error('登录已过期，请重新登录');
        }
        // 清除本地存储的认证信息
        localStg.remove('token');
        localStg.remove('refreshToken');
        localStg.remove('userInfo');
        
        // 重置store并跳转到登录页
        authStore.resetStore();
        
        // 延迟重置标志，允许后续正常登录
        setTimeout(() => {
          isLoggingOut = false;
        }, 1000);
        
        return null;
      }
      
      // 403 表示权限不足
      if (responseCode === 403) {
        window.$message?.error('权限不足，无法访问该资源');
        return null;
      }

      // 模态登出错误码
      const modalLogoutCodes = [10005];
      if (modalLogoutCodes.includes(responseCode) && !request.state.errMsgStack?.includes(response.data.message)) {
        request.state.errMsgStack = [...(request.state.errMsgStack || []), response.data.message];

        window.addEventListener('beforeunload', handleLogout);

        window.$messageBox
          ?.confirm(response.data.message, $t('common.error'), {
            confirmButtonText: $t('common.confirm'),
            cancelButtonText: $t('common.cancel'),
            type: 'error',
            closeOnClickModal: false,
            closeOnPressEscape: false
          })
          .then(() => {
            logoutAndCleanup();
          });

        return null;
      }

      // token过期错误码
      const expiredTokenCodes = [10004];
      if (expiredTokenCodes.includes(responseCode)) {
        const success = await handleExpiredRequest(request.state);
        if (success) {
          const Authorization = getAuthorization();
          Object.assign(response.config.headers, { Authorization });

          return instance.request(response.config) as Promise<AxiosResponse>;
        }
      }

      return null;
    },
    onError(error) {
      let message = error.message;
      let backendErrorCode = '';
      let httpStatus = error.response?.status;

      if (error.code === BACKEND_ERROR_CODE) {
        message = error.response?.data?.message || message;
        backendErrorCode = String(error.response?.data?.code || '');
      }

      // 处理HTTP 401状态码
      if (httpStatus === 401) {
        if (!isLoggingOut) {
          isLoggingOut = true;
          window.$message?.error('登录已过期，请重新登录');
          
          // 清除本地存储的认证信息
          localStg.remove('token');
          localStg.remove('refreshToken');
          localStg.remove('userInfo');
          
          // 跳转到登录页
          const authStore = useAuthStore();
          authStore.resetStore();
          
          setTimeout(() => {
            isLoggingOut = false;
          }, 1000);
        }
        return;
      }

      // 模态登出错误不显示错误消息
      const modalLogoutCodes = ['10005'];
      if (modalLogoutCodes.includes(backendErrorCode)) {
        return;
      }

      // token过期时不显示错误消息
      const expiredTokenCodes = ['10004'];
      if (expiredTokenCodes.includes(backendErrorCode)) {
        return;
      }

      showErrorMsg(request.state, message);
    }
  }
);

export const demoRequest = createRequest(
  {
    baseURL: otherBaseURL.demo
  },
  {
    transform(response: AxiosResponse<App.Service.DemoResponse>) {
      return response.data.result;
    },
    async onRequest(config) {
      const { headers } = config;

      // set token
      const token = localStg.get('token');
      const Authorization = token ? `Bearer ${token}` : null;
      Object.assign(headers, { Authorization });

      return config;
    },
    isBackendSuccess(response) {
      // when the backend response code is "200", it means the request is success
      // you can change this logic by yourself
      return response.data.status === '200';
    },
    async onBackendFail(_response) {
      // when the backend response code is not "200", it means the request is fail
      // for example: the token is expired, refresh token and retry request
    },
    onError(error) {
      // when the request is fail, you can show error message

      let message = error.message;

      // show backend error message
      if (error.code === BACKEND_ERROR_CODE) {
        message = error.response?.data?.message || message;
      }

      window.$message?.error(message);
    }
  }
);
