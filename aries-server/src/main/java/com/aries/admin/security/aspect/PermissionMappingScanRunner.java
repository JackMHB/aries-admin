package com.aries.admin.security.aspect;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.framework.base.controller.BaseController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 权限映射启动期扫描（规范 10.4.1「默认拒绝 + 启动期扫描告警」）
 *
 * <p>启动时遍历全部 Controller 端点，凡是「有权限模块归属、且方法名未命中权限映射」的端点
 * 打 WARN 告警——运维/开发在启动日志中即可发现权限映射缺口，避免等到运行期 403 才发现。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionMappingScanRunner implements SmartInitializingSingleton {

    private final RequestMappingHandlerMapping requestMappingHandlerMapping;

    @Override
    public void afterSingletonsInstantiated() {
        int unmatched = 0;
        Map<RequestMappingInfo, HandlerMethod> handlers = requestMappingHandlerMapping.getHandlerMethods();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlers.entrySet()) {
            HandlerMethod handlerMethod = entry.getValue();
            Class<?> beanType = handlerMethod.getBeanType();
            String controllerName = beanType.getSimpleName();

            String module = resolveModule(beanType);
            if (module == null) {
                continue;
            }
            Method method = handlerMethod.getMethod();
            String suffix = BaseControllerPermissionAspect.resolvePermissionSuffix(method.getName());
            if (suffix == null) {
                unmatched++;
                log.warn("权限映射缺口（默认拒绝）：{}#{} {} —— 请在 BaseControllerPermissionAspect 补充映射或改用 @SaCheckPermission",
                        controllerName, method.getName(), entry.getKey().getPatternsCondition());
            }
        }
        if (unmatched == 0) {
            log.info("权限映射启动期扫描通过：全部端点均命中权限映射");
        } else {
            log.warn("权限映射启动期扫描发现 {} 个未匹配端点（这些端点运行期将被默认拒绝）", unmatched);
        }
    }

    private String resolveModule(Class<?> beanType) {
        if (BaseController.class.isAssignableFrom(beanType)) {
            try {
                Object instance = beanType.getDeclaredConstructor().newInstance();
                return ((BaseController<?, ?>) instance).permissionModule();
            } catch (Exception e) {
                PermissionModule annotation = beanType.getAnnotation(PermissionModule.class);
                return annotation != null ? annotation.value() : null;
            }
        }
        PermissionModule annotation = beanType.getAnnotation(PermissionModule.class);
        return annotation != null ? annotation.value() : null;
    }

    /**
     * 与 BaseControllerPermissionAspect 保持一致的映射规则（运行期拒绝与启动期告警同一套口径）
     */
    private String resolveSuffix(String methodName) {
        if (methodName.startsWith("check") || methodName.startsWith("get")
                || methodName.startsWith("select") || methodName.startsWith("list")) {
            return "query";
        }
        if (methodName.startsWith("add") || methodName.startsWith("save")) {
            return "add";
        }
        if (methodName.startsWith("update") || methodName.startsWith("reset")) {
            return "edit";
        }
        if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            return "remove";
        }
        return null;
    }
}
