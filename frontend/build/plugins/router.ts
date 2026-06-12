import type { RouteMeta } from 'vue-router';
import ElegantVueRouter from '@elegant-router/vue/vite';
import type { RouteKey } from '@elegant-router/types';

export function setupElegantRouter() {
  return ElegantVueRouter({
    layouts: {
      base: 'src/layouts/base-layout/index.vue',
      blank: 'src/layouts/blank-layout/index.vue'
    },
    customRoutes: {
      names: [
        'exception_403',
        'exception_404',
        'exception_500',
        'document_project',
        'document_project-link',
        'document_vue',
        'document_vite',
        'document_unocss',
        'document_naive',
        'document_antd',
        'document_element-plus',
        'document_alova'
      ]
    },
    routePathTransformer(routeName, routePath) {
      const key = routeName as RouteKey;

      if (key === 'login') {
        const modules: UnionKey.LoginModule[] = ['pwd-login', 'code-login', 'register', 'reset-pwd', 'bind-wechat'];

        const moduleReg = modules.join('|');

        return `/login/:module(${moduleReg})?`;
      }

      return routePath;
    },
    onRouteMetaGen(routeName) {
      const key = routeName as RouteKey;

      const constantRoutes: RouteKey[] = ['login', '403', '404', '500'];
      
      // 需要隐藏父级菜单的模块（子菜单直接显示为一级）
      const hiddenParentRoutes: RouteKey[] = ['public-module', 'student-module', 'teacher-module', 'admin-module'];
      
      // 路由角色配置
      const routeRolesMap: Record<string, string[]> = {
        // 仅学生可见
        'public-module_scales': ['STUDENT'],
        // 学生和教师可见
        'public-module_health-zone': ['STUDENT', 'TEACHER'],
        'public-module_messages': ['STUDENT', 'TEACHER'],
        'public-module_chat': ['STUDENT', 'TEACHER'],
      };

      const meta: Partial<RouteMeta> = {
        title: key,
        i18nKey: `route.${key}` as App.I18n.I18nKey
      };

      if (constantRoutes.includes(key)) {
        meta.constant = true;
      }
      
      // 隐藏父级模块菜单
      if (hiddenParentRoutes.includes(key)) {
        meta.hideInMenu = true;
      }
      
      // 设置路由角色
      if (routeRolesMap[key]) {
        meta.roles = routeRolesMap[key];
      }

      return meta;
    }
  });
}
