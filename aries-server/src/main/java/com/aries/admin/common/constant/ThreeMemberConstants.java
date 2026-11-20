package com.aries.admin.common.constant;

import cn.dev33.satoken.stp.StpUtil;
import com.aries.admin.common.exception.BusinessException;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 等保三员（三权分立）常量与校验工具类。
 *
 * <p>等保 2.0 要求系统管理员、安全管理员、审计管理员三员相互独立、相互制约：
 * <ul>
 *     <li><b>互斥</b>：同一用户不得同时拥有多个三员角色；</li>
 *     <li><b>越权防护</b>：三员之间不可互相管理（跨角色）；</li>
 *     <li><b>审计日志防篡改</b>：操作/登录/接口三类审计日志只增不减，任何人禁止删除或清空；</li>
 *     <li><b>超管例外</b>：{@code SUPER_ADMIN}（仅 admin 账号）可越过三员约束，用于应急。
 * </ul>
 *
 * @author Aries
 */
public final class ThreeMemberConstants {

    /** 系统管理员（role_key = system）：负责系统运行维护（用户、部门、配置、监控等），不含权限管理 */
    public static final String SYS_ADMIN = "system";
    /** 安全管理员（role_key = security）：负责安全策略与权限分配（角色、菜单） */
    public static final String SEC_ADMIN = "security";
    /** 审计管理员（role_key = audit）：负责审计日志的查看与监督 */
    public static final String AUDIT_ADMIN = "audit";
    /** 超级管理员（role_key = admin，不受三员约束，仅 admin 账号，用于应急） */
    public static final String SUPER_ADMIN = "admin";

    /** 三员角色集合（系统/安全/审计管理员） */
    public static final Set<String> THREE_MEMBER_ROLES = Set.of(SYS_ADMIN, SEC_ADMIN, AUDIT_ADMIN);

    private ThreeMemberConstants() {
    }

    public static boolean isThreeMember(String roleKey) {
        return roleKey != null && THREE_MEMBER_ROLES.contains(roleKey);
    }

    public static boolean containsThreeMember(Collection<String> roles) {
        return roles != null && roles.stream().anyMatch(THREE_MEMBER_ROLES::contains);
    }

    public static boolean isSuperAdmin(Collection<String> roles) {
        return roles != null && roles.contains(SUPER_ADMIN);
    }

    /**
     * 互斥校验：同一用户不得同时拥有多个三员角色。
     *
     * @param roleKeys 角色 key 集合（本次要分配或校验的角色）
     */
    public static void assertNoConflict(Collection<String> roleKeys) {
        if (roleKeys == null) {
            return;
        }
        long count = roleKeys.stream().filter(THREE_MEMBER_ROLES::contains).count();
        if (count > 1) {
            throw BusinessException.of("三员角色互斥：一个用户不能同时拥有多个三员角色（系统管理员/安全管理员/审计管理员）");
        }
    }

    /**
     * 越权防护（分配角色时）：操作者只能分配自己所属的三员角色，
     * 且不能给"已拥有其他三员角色"的目标用户改角色（防止绕过互斥规则）。
     *
     * @param operatorRoles       当前操作者角色 key 集合
     * @param targetExistingRoles 目标用户当前已有角色 key 集合
     * @param assignedRoleKeys    本次要分配的角色 key 集合
     */
    public static void assertAssignable(Collection<String> operatorRoles,
                                        Collection<String> targetExistingRoles,
                                        Collection<String> assignedRoleKeys) {
        // 超管放行
        if (isSuperAdmin(operatorRoles)) {
            return;
        }
        Set<String> opThree = operatorRoles.stream()
                .filter(THREE_MEMBER_ROLES::contains).collect(Collectors.toSet());

        if (opThree.isEmpty()) {
            // 操作者不是三员，则完全禁止分配任何三员角色
            if (containsThreeMember(assignedRoleKeys)) {
                throw BusinessException.of("无权分配三员角色");
            }
        } else {
            // 操作者只能分配自己所属的三员角色
            for (String assigned : assignedRoleKeys) {
                if (isThreeMember(assigned) && !opThree.contains(assigned)) {
                    throw BusinessException.of("无权分配三员角色：" + assigned);
                }
            }
        }

        // 不能修改"拥有其他三员角色"的目标用户（防止降权/提权绕过互斥）
        assertCanManage(operatorRoles, targetExistingRoles);
    }

    /**
     * 越权防护（用户管理写操作）：三员之间相互独立，禁止跨角色管理其他三员账号。
     * 同角色三员之间可互管；超管可管理所有。
     *
     * @param operatorRoles 当前操作者角色 key 集合
     * @param targetRoles   目标用户角色 key 集合
     */
    public static void assertCanManage(Collection<String> operatorRoles,
                                       Collection<String> targetRoles) {
        // 超管放行
        if (isSuperAdmin(operatorRoles)) {
            return;
        }
        Set<String> opThree = operatorRoles.stream()
                .filter(THREE_MEMBER_ROLES::contains).collect(Collectors.toSet());
        if (opThree.isEmpty()) {
            return;
        }
        Set<String> tgThree = targetRoles.stream()
                .filter(THREE_MEMBER_ROLES::contains).collect(Collectors.toSet());

        for (String t : tgThree) {
            if (!opThree.contains(t)) {
                throw BusinessException.of("三员相互独立，禁止跨角色管理其他三员账号（" + t + "）");
            }
        }
    }

    /**
     * 审计日志防篡改：禁止删除/清空三类审计日志，任何角色（含超管）均不允许。
     */
    public static void assertAuditLogProtected() {
        throw BusinessException.of("审计日志受保护：操作日志、登录日志、接口日志只增不减，禁止删除或清空");
    }

    /**
     * 获取当前登录操作者的三员角色集合（安全兜底：未登录时返回空集合）。
     */
    public static List<String> currentOperatorRoles() {
        try {
            return StpUtil.getRoleList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
