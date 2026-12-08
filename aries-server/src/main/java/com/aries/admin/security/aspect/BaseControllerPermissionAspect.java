package com.aries.admin.security.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.annotation.RequiresPermission;
import com.aries.admin.framework.base.controller.BaseController;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controller 权限切面（规范 10.4.1：默认拒绝）
 *
 * <p>【强制】 改造要点（决策 D 绑定任务）：
 * ① 未命中权限映射的方法一律 <b>403 拒绝</b> 并打 WARN（原实现静默放行，属越权漏洞）；
 * ② 废除 LIST_ONLY_MODULES 宽松策略（list 权限不再覆盖全部操作）；
 * ③ 查询类操作保留「有 :list 即可读」的合理粒度；
 * ④ 启动期扫描见 {@link PermissionMappingScanRunner}。</p>
 */
@Slf4j
@Aspect
@Component
@Order(0)
public class BaseControllerPermissionAspect {

    /** 已告警过的方法缓存（每方法只告警一次） */
    private static final Set<String> WARNED_METHODS = ConcurrentHashMap.newKeySet();

    /** 方法名 → 权限后缀映射（方法名未随 RESTful URL 改造变化） */
    public static final Map<String, String> METHOD_PERMISSION_SUFFIX = Map.ofEntries(
            Map.entry("list", "list"),
            Map.entry("getById", "query"),
            Map.entry("page", "list"),
            Map.entry("pageList", "list"),
            Map.entry("tree", "list"),
            Map.entry("optionselect", "list"),
            Map.entry("options", "list"),
            Map.entry("save", "add"),
            Map.entry("saveBatch", "add"),
            Map.entry("upsert", "add"),
            Map.entry("update", "edit"),
            Map.entry("saveOrUpdate", "edit"),
            Map.entry("getAll", "list"),
            Map.entry("getPublic", "list"),
            Map.entry("saveAll", "edit"),
            Map.entry("saveGroup", "edit"),
            Map.entry("changeStatus", "edit"),
            Map.entry("resetPwd", "edit"),
            Map.entry("changePassword", "edit"),
            Map.entry("updateProfile", "edit"),
            Map.entry("run", "edit"),
            Map.entry("executions", "edit"),
            Map.entry("kickout", "edit"),
            Map.entry("checkCron", "query"),
            Map.entry("checkAuth", "query"),
            Map.entry("authRole", "edit"),
            Map.entry("authDept", "edit"),
            Map.entry("authPost", "edit"),
            Map.entry("authMenu", "edit"),
            Map.entry("refreshCache", "edit"),
            Map.entry("refreshType", "edit"),
            Map.entry("refreshData", "edit"),
            Map.entry("refreshAllCache", "edit"),
            Map.entry("refreshTypeCache", "edit"),
            Map.entry("refreshDataCache", "edit"),
            Map.entry("deleteById", "remove"),
            Map.entry("deleteBatch", "remove"),
            Map.entry("deleteByKey", "remove"),
            Map.entry("clean", "clear"),
            Map.entry("clear", "clear"),
            Map.entry("count", "query"),
            Map.entry("export", "export"),
            Map.entry("exportExcel", "export"),
            Map.entry("import", "import"),
            Map.entry("importData", "import"),
            Map.entry("importTemplate", "import"),
            Map.entry("info", "query"),
            Map.entry("resources", "query"),
            Map.entry("alerts", "query"),
            Map.entry("overview", "query"),
            Map.entry("process", "query"),
            Map.entry("recent", "query"),
            Map.entry("stats", "query"),
            Map.entry("monitor", "query"),
            Map.entry("logs", "query"),
            Map.entry("checkUsernameUnique", "query"),
            Map.entry("checkEmailUnique", "query"),
            Map.entry("checkPhoneUnique", "query"),
            Map.entry("checkRoleCodeUnique", "query"),
            Map.entry("checkRoleKeyUnique", "query"),
            Map.entry("checkPostCodeUnique", "query"),
            Map.entry("checkPostNameUnique", "query"),
            Map.entry("checkDeptCodeUnique", "query"),
            Map.entry("checkDeptNameUnique", "query"),
            Map.entry("checkMenuCodeUnique", "query"),
            Map.entry("checkPermsUnique", "query"),
            Map.entry("checkConfigKeyUnique", "query")
    );

    @Before("execution(* com.aries.admin.module..*Controller.*(..))")
    public void checkControllerPermission(JoinPoint joinPoint) {
        Object target = joinPoint.getTarget();
        String module = resolvePermissionModule(target);
        if (module == null) {
            return;
        }

        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        if (!hasRestMapping(method)) {
            return;
        }

        // 公开接口（如登录页拉取站点配置）无需登录与权限
        if (isPublicEndpoint(method)) {
            return;
        }

        // 显式注解优先：@RequiresPermission 直接指定权限后缀，跳过方法名推导
        RequiresPermission explicit = method.getAnnotation(RequiresPermission.class);
        if (explicit != null) {
            checkPermission(module, explicit.value());
            return;
        }

        String suffix = resolvePermissionSuffix(method.getName());
        if (suffix == null) {
            // 【强制】 默认拒绝：未匹配映射 → 403 + 告警（规范 10.4.1）
            String key = target.getClass().getSimpleName() + "#" + method.getName();
            if (WARNED_METHODS.add(key)) {
                log.warn("权限切面默认拒绝：端点未匹配权限映射 {}#{}，请补充映射或显式权限注解", target.getClass().getSimpleName(), method.getName());
            }
            StpUtil.checkPermission(module + ":*");
            return;
        }

        checkPermission(module, suffix);
    }

    /** 校验权限：精确权限优先，查询类操作允许 :list 覆盖 */
    private void checkPermission(String module, String suffix) {
        String permission = module + ":" + suffix;
        if (StpUtil.hasPermission(permission)) {
            return;
        }
        if ("query".equals(suffix) && StpUtil.hasPermission(module + ":list")) {
            return;
        }
        StpUtil.checkPermission(permission);
    }

    private String resolvePermissionModule(Object target) {
        if (target instanceof BaseController<?, ?> baseController) {
            return baseController.permissionModule();
        }
        PermissionModule annotation = target.getClass().getAnnotation(PermissionModule.class);
        return annotation != null ? annotation.value() : null;
    }

    public static String resolvePermissionSuffix(String methodName) {
        String suffix = METHOD_PERMISSION_SUFFIX.get(methodName);
        if (suffix != null) {
            return suffix;
        }
        if (methodName.startsWith("check")) {
            return "query";
        }
        if (methodName.startsWith("add")) {
            return "add";
        }
        if (methodName.startsWith("update")) {
            return "edit";
        }
        if (methodName.startsWith("reset")) {
            return "edit";
        }
        if (methodName.startsWith("get") || methodName.startsWith("select") || methodName.startsWith("list")) {
            return "query";
        }
        if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            return "remove";
        }
        return null;
    }

    private boolean hasRestMapping(Method method) {
        return method.isAnnotationPresent(GetMapping.class)
                || method.isAnnotationPresent(PostMapping.class)
                || method.isAnnotationPresent(PutMapping.class)
                || method.isAnnotationPresent(DeleteMapping.class)
                || method.isAnnotationPresent(RequestMapping.class);
    }

    /** 无需登录的公开读接口 */
    private boolean isPublicEndpoint(Method method) {
        return "getPublic".equals(method.getName());
    }
}
