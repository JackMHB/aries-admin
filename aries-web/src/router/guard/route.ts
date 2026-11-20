import type {
  NavigationGuardNext,
  RouteLocationNormalized,
  Router
} from 'vue-router';
import type { RouteKey } from '@elegant-router/types';
import { useAuthStore } from '@/store/modules/auth';
import { useRouteStore } from '@/store/modules/route';
import { localStg } from '@/utils/storage';

// 全局初始化状态
let isInitializing = false;
let initPromise: Promise<void> | null = null;

/**
 * create route guard
 *
 * @param router router instance
 */
export function createRouteGuard(router: Router) {
  router.beforeEach(async (to, from, next) => {
    console.log('🛡️ 路由守卫开始:', {
      to: to.name,
      path: to.path,
      from: from.name,
      constant: to.meta?.constant
    });

    const loginRoute: RouteKey = 'login';

    const isLogin = Boolean(localStg.get('token'));
    const isConstantRoute = to.meta?.constant === true;
    const isLoginRoute = to.name === loginRoute;
    const is404Route = to.name === 'not-found';

    console.log('🛡️ 状态检查:', {
      isLogin,
      isConstantRoute,
      isLoginRoute,
      is404Route,
      token: localStg.get('token') ? '存在' : '不存在'
    });

    // 已登录访问 404：多为刷新时动态路由尚未注册，先走初始化，不要直接踢回首页
    if (is404Route && isLogin) {
      const routeStore = useRouteStore();
      if (routeStore.isInitAuthRoute) {
        // 动态路由已就绪仍 404：若路径本身像业务页，再试一次原路径；否则回首页
        const intended = getIntendedPath(to);
        if (intended && intended !== '/home' && routeExists(router, intended)) {
          console.log('🛡️ 404 但目标路由已存在，重新导航:', intended);
          next({ path: intended, replace: true });
          return;
        }
        console.log('🛡️ 认证路由已初始化且目标不存在，重定向到首页');
        next({ path: '/home', replace: true });
        return;
      }
      // 未初始化：继续往下走初始化流程
      console.log('🛡️ 刷新命中404占位，准备初始化动态路由后恢复原路径');
    } else if (isConstantRoute && !is404Route) {
      // 1. 其他常量路由（登录页、根路由等）直接放行
      console.log('🛡️ 常量路由，直接放行');
      next();
      return;
    }

    // 2. 已登录用户访问登录页，重定向到首页
    if (isLoginRoute && isLogin) {
      console.log('🛡️ 已登录访问登录页，重定向到首页');
      next({ path: '/home', replace: true });
      return;
    }

    // 3. 未登录用户访问非常量路由，重定向到登录页
    if (!isLogin) {
      console.log('🛡️ 未登录访问受保护路由，重定向到登录页');
      next({
        name: loginRoute,
        query: { redirect: to.fullPath },
        replace: true
      });
      return;
    }

    // 4. 已登录用户访问受保护路由
    console.log('🛡️ 已登录用户访问受保护路由');
    const routeStore = useRouteStore();
    const authStore = useAuthStore();

    console.log('🛡️ 路由状态:', {
      isInitConstantRoute: routeStore.isInitConstantRoute,
      isInitAuthRoute: routeStore.isInitAuthRoute,
      hasUserId: !!authStore.userInfo.userId,
      userId: authStore.userInfo.userId,
      userName: authStore.userInfo.userName
    });

    // 如果认证路由未初始化，则初始化
    if (!routeStore.isInitAuthRoute) {
      console.log('🛡️ 认证路由未初始化，开始初始化流程...');

      // 如果正在初始化，等待初始化完成
      if (isInitializing && initPromise) {
        console.log('🛡️ 正在初始化中，等待完成...');
        try {
          await initPromise;
          console.log('🛡️ 等待初始化完成，重新检查路由');
          next({ path: getIntendedPath(to), replace: true });
          return;
        } catch (error) {
          console.error('🛡️ 等待初始化失败:', error);
          next({ name: loginRoute, replace: true });
          return;
        }
      }

      // 开始初始化
      isInitializing = true;
      initPromise = (async () => {
        try {
          // 步骤1: 确保常量路由已初始化
          if (!routeStore.isInitConstantRoute) {
            console.log('🛡️ 步骤1: 初始化常量路由...');
            await routeStore.initConstantRoute();
            console.log('🛡️ 步骤1: 常量路由初始化完成');
          }

          // 步骤2: 确保用户信息存在
          if (!authStore.userInfo.userId) {
            console.log('🛡️ 步骤2: 用户信息不存在，重新获取...');
            await authStore.initUserInfo();
            console.log('🛡️ 步骤2: 用户信息获取完成');

            if (!authStore.userInfo.userId) {
              console.log('🛡️ 步骤2: 获取用户信息失败，userId仍为空');
              throw new Error('获取用户信息失败');
            }
          }

          // 步骤3: 初始化认证路由
          console.log('🛡️ 步骤3: 初始化认证路由...');
          await routeStore.initAuthRoute();
          console.log('🛡️ 步骤3: 认证路由初始化完成');

          // 步骤4: 等待路由注册完成
          console.log('🛡️ 步骤4: 等待路由注册完成...');
          await new Promise(resolve => setTimeout(resolve, 50));

          console.log('🛡️ 所有初始化步骤完成');
        } finally {
          isInitializing = false;
          initPromise = null;
        }
      })();

      try {
        await initPromise;

        const intended = getIntendedPath(to);
        const canAccess = routeExists(router, intended);

        console.log('🛡️ 路由检查结果:', {
          targetPath: intended,
          targetName: to.name,
          routeFound: canAccess,
          totalRoutes: router.getRoutes().length
        });

        // 刷新时先匹配到 not-found：动态路由注册后按原 URL 重新进入
        if (canAccess && intended) {
          console.log('🛡️ 动态路由已就绪，恢复访问:', intended);
          next({ path: intended, replace: true });
          return;
        }

        console.log('🛡️ 目标路由不存在，重定向到首页');
        next({ path: '/home', replace: true });
        return;
      } catch (error) {
        console.error('🛡️ 初始化过程中发生错误:', error);
        if (error instanceof Error) {
          console.error('🛡️ 错误详情:', error.message);
          console.error('🛡️ 错误堆栈:', error.stack);
        }

        next({
          name: loginRoute,
          replace: true
        });
        return;
      }
    }

    console.log('🛡️ 认证路由已初始化，直接放行');
    next();
  });
}

/** 获取用户真实想访问的路径（刷新命中404时仍保留原 path） */
function getIntendedPath(to: RouteLocationNormalized) {
  const raw = to.fullPath || to.path || '/home';
  if (!raw || raw === '/') return '/home';
  // 去掉可能的 hash 路由前缀异常
  return raw.startsWith('/') ? raw : `/${raw}`;
}

function routeExists(router: Router, fullPath: string) {
  try {
    const resolved = router.resolve(fullPath);
    if (!resolved || resolved.name === 'not-found') return false;
    return resolved.matched.some(record => record.name !== 'not-found');
  } catch {
    return false;
  }
}
