package com.aries.admin.common.quartz.util;

import cn.hutool.core.util.StrUtil;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.common.util.SpringUtils;
import com.aries.admin.module.system.entity.SysJob;
import org.quartz.CronExpression;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.List;

/**
 * 任务调用工具：解析 invokeTarget 并反射执行
 * 格式：beanName.methodName('param1', true, 1L)
 *
 * <p>【强制】 安全约束（规范 10.4.1「动态执行白名单」）：仅允许调用
 * {@code com.aries.admin.job.task} 包内 Spring Bean 的方法；
 * 【强制】 禁止 Class.forName 实例化任意类（原实现 RCE 风险点，已移除）。</p>
 */
public final class JobInvokeUtil {

    /** 任务 Bean 白名单包前缀 */
    private static final String TASK_PACKAGE_PREFIX = "com.aries.admin.job.task";

    private JobInvokeUtil() {
    }

    public static void invokeMethod(SysJob sysJob) throws Exception {
        String invokeTarget = sysJob.getInvokeTarget();
        String beanName = getBeanName(invokeTarget);
        String methodName = getMethodName(invokeTarget);
        List<Object[]> methodParams = getMethodParams(invokeTarget);

        // 【强制】 白名单（规范 10.4.1）：全限定类名形式一律拒绝（防任意类实例化 RCE）
        if (isValidClassName(beanName)) {
            throw new BusinessException("定时任务目标禁止使用全限定类名: " + invokeTarget);
        }
        Object bean = SpringUtils.getBean(beanName);
        Package pkg = bean.getClass().getPackage();
        if (pkg == null || !pkg.getName().startsWith(TASK_PACKAGE_PREFIX)) {
            throw new BusinessException("定时任务目标不在任务白名单包 " + TASK_PACKAGE_PREFIX + " 内: " + beanName);
        }
        invokeMethod(bean, methodName, methodParams);
    }

    private static void invokeMethod(Object bean, String methodName, List<Object[]> methodParams)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        if (methodParams != null && !methodParams.isEmpty()) {
            Method method = bean.getClass().getDeclaredMethod(methodName, getMethodParamsType(methodParams));
            method.invoke(bean, getMethodParamsValue(methodParams));
        } else {
            Method method = bean.getClass().getDeclaredMethod(methodName);
            method.invoke(bean);
        }
    }

    public static boolean isValidClassName(String invokeTarget) {
        return StrUtil.count(invokeTarget, '.') > 1;
    }

    public static String getBeanName(String invokeTarget) {
        String beanName = StrUtil.subBefore(invokeTarget, "(", false);
        return StrUtil.subBefore(beanName, ".", true);
    }

    public static String getMethodName(String invokeTarget) {
        String methodName = StrUtil.subBefore(invokeTarget, "(", false);
        return StrUtil.subAfter(methodName, ".", true);
    }

    public static List<Object[]> getMethodParams(String invokeTarget) {
        String methodStr = StrUtil.subBetween(invokeTarget, "(", ")");
        if (StrUtil.isBlank(methodStr)) {
            return null;
        }
        String[] methodParams = methodStr.split(",(?=([^\"']*[\"'][^\"']*[\"'])*[^\"']*$)");
        List<Object[]> classs = new LinkedList<>();
        for (String methodParam : methodParams) {
            String str = StrUtil.trim(methodParam);
            if (StrUtil.startWithIgnoreCase(str, "'") || StrUtil.startWithIgnoreCase(str, "\"")) {
                classs.add(new Object[]{StrUtil.sub(str, 1, str.length() - 1), String.class});
            } else if ("true".equalsIgnoreCase(str) || "false".equalsIgnoreCase(str)) {
                classs.add(new Object[]{Boolean.valueOf(str), Boolean.class});
            } else if (StrUtil.endWithIgnoreCase(str, "L")) {
                classs.add(new Object[]{Long.valueOf(StrUtil.sub(str, 0, str.length() - 1)), Long.class});
            } else if (StrUtil.contains(str, ".")) {
                classs.add(new Object[]{Double.valueOf(str), Double.class});
            } else {
                classs.add(new Object[]{Integer.valueOf(str), Integer.class});
            }
        }
        return classs;
    }

    public static Class<?>[] getMethodParamsType(List<Object[]> methodParams) {
        Class<?>[] classs = new Class<?>[methodParams.size()];
        int index = 0;
        for (Object[] os : methodParams) {
            classs[index] = (Class<?>) os[1];
            index++;
        }
        return classs;
    }

    public static Object[] getMethodParamsValue(List<Object[]> methodParams) {
        Object[] classs = new Object[methodParams.size()];
        int index = 0;
        for (Object[] os : methodParams) {
            classs[index] = os[0];
            index++;
        }
        return classs;
    }

    public static boolean isValidCron(String cronExpression) {
        return StrUtil.isNotBlank(cronExpression) && CronExpression.isValidExpression(cronExpression);
    }
}
