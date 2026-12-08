package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.aries.admin.module.system.entity.SysUser;
import com.aries.admin.module.system.entity.SysUserDept;
import com.aries.admin.module.system.entity.SysUserPost;
import com.aries.admin.module.system.entity.SysUserRole;
import com.aries.admin.common.constant.ThreeMemberConstants;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.common.util.PasswordUtils;
import com.aries.admin.module.system.mapper.SysUserDeptMapper;
import com.aries.admin.module.system.mapper.SysUserMapper;
import com.aries.admin.module.system.mapper.SysUserPostMapper;
import com.aries.admin.module.system.mapper.SysRoleMapper;
import com.aries.admin.module.system.mapper.SysUserRoleMapper;
import com.aries.admin.module.system.service.ISysUserService;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



/**
 * 系统用户Service实现类
 * 继承 BaseServiceImpl 获得更多便捷方法
 *
 * @author Aries
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends BaseServiceImpl<SysUser> implements ISysUserService {

    
    private final SysUserMapper sysUserMapper;
    private final com.aries.admin.module.system.service.SysDataTracerService dataTracerService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private final com.aries.admin.module.system.service.ISysSettingService settingService;
    private final com.aries.admin.module.system.service.SysPasswordLogService passwordLogService;

    
    private final SysUserRoleMapper sysUserRoleMapper;

    
    private final SysUserDeptMapper sysUserDeptMapper;

    
    private final SysUserPostMapper sysUserPostMapper;

    private final SysRoleMapper sysRoleMapper;

    @Override
    public SysUser selectByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    @Override
    public SysUser selectByEmail(String email) {
        return sysUserMapper.selectByEmail(email);
    }

    @Override
    public SysUser selectByPhone(String phone) {
        return sysUserMapper.selectByPhone(phone);
    }

    @Override
    public SysUser selectUserDetailById(Long userId) {
        return sysUserMapper.selectUserDetailById(userId);
    }

    @Override
    public Page<SysUser> selectUserPage(Page<SysUser> page, SysUser user) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(user.getUsername())) {
            query.like("username", user.getUsername());
        }
        if (StringUtils.hasText(user.getNickname())) {
            query.like("nickname", user.getNickname());
        }
        if (StringUtils.hasText(user.getPhone())) {
            query.like("phone", user.getPhone());
        }
        if (StringUtils.hasText(user.getEmail())) {
            query.like("email", user.getEmail());
        }
        if (user.getGender() != null) {
            query.eq("gender", user.getGender());
        }
        if (user.getStatus() != null) {
            query.eq("status", user.getStatus());
        }
        if (user.getUserType() != null) {
            query.eq("user_type", user.getUserType());
        }

        query.orderByDesc("create_time");

        return this.page(page, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertUser(SysUser user) {
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getUserType() == null) {
            user.setUserType(1);
        }
        if (user.getLoginCount() == null) {
            user.setLoginCount(0);
        }

        // 密码加密处理
        if (user.getPassword() != null) {
            user.setPassword(PasswordUtils.encrypt(user.getPassword()));
        }

        // 插入用户
        boolean result = this.save(user);

        // 等保：初始密码落历史（供近 N 次不可重复校验）
        if (result && user.getPassword() != null) {
            passwordLogService.saveLog(user.getId(), null, user.getPassword());
        }

        // 分配角色
        if (result && user.getRoleIds() != null && !user.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), user.getRoleIds().toArray(new Long[0]));
        }

        // 分配部门
        if (result && user.getDeptIds() != null && !user.getDeptIds().isEmpty()) {
            // 默认第一个为主部门
            Long mainDeptId = user.getDeptIds().get(0);
            assignDepts(user.getId(), user.getDeptIds().toArray(new Long[0]), mainDeptId);
        }

        // 分配岗位
        if (result && user.getPostIds() != null && !user.getPostIds().isEmpty()) {
            assignPosts(user.getId(), user.getPostIds().toArray(new Long[0]));
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(SysUser user) {
        // 🔴 隐私保护：前端回传的是脱敏手机号（184****8369），不能覆盖库中真实值——置 null 跳过该字段更新
        if (user.getPhone() != null && user.getPhone().contains("****")) {
            user.setPhone(null);
        }

        // 更新用户（字段级留痕统一在覆写的 updateById 中处理）
        boolean result = this.updateById(user);

        if (result) {
            // 重新分配角色
            if (user.getRoleIds() != null) {
                assignRoles(user.getId(), user.getRoleIds().toArray(new Long[0]));
            }

            // 重新分配部门
            if (user.getDeptIds() != null) {
                // 默认第一个为主部门
                Long mainDeptId = user.getDeptIds().isEmpty() ? null : user.getDeptIds().get(0);
                assignDepts(user.getId(), user.getDeptIds().toArray(new Long[0]), mainDeptId);
            }

            // 重新分配岗位
            if (user.getPostIds() != null) {
                assignPosts(user.getId(), user.getPostIds().toArray(new Long[0]));
            }
        }

        return result;
    }

    /**
     * 等保 datatracer：覆写 updateById 统一拦截所有用户更新路径
     * （BaseController.update / updateUser / resetPassword 等都汇入此方法），
     * 更新前后各取一次脱敏快照做字段级 diff——真实值永不入留痕。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(SysUser entity) {
        if (entity == null || entity.getId() == null) {
            return super.updateById(entity);
        }
        SysUser oldUser = this.getById(entity.getId());
        com.aries.admin.module.system.dto.UserTraceSnapshot oldSnapshot =
                com.aries.admin.module.system.dto.UserTraceSnapshot.from(oldUser, objectMapper);
        boolean result = super.updateById(entity);
        if (result) {
            SysUser newUser = this.getById(entity.getId());
            dataTracerService.update(entity.getId(), 1, oldSnapshot,
                    com.aries.admin.module.system.dto.UserTraceSnapshot.from(newUser, objectMapper));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUsers(Long[] userIds) {
        if (userIds == null || userIds.length == 0) {
            return false;
        }

        // 【强制】 三员防护：三员账号受保护，跨员管理拒绝
        java.util.List<String> operatorRoles = ThreeMemberConstants.currentOperatorRoles();
        for (Long uid : userIds) {
            ThreeMemberConstants.assertCanManage(operatorRoles, getRoleKeysByUserId(uid));
        }

        try {
            for (Long userId : userIds) {
                // 先检查是否管理员账号，避免删除管理员
                SysUser user = this.getById(userId);
                if (user != null && "admin".equals(user.getUsername())) {
                    throw new BusinessException("管理员账号不能删除");
                }

                // 删除用户角色关联
                QueryWrapper userRoleQuery = new QueryWrapper<>()
                        .eq("user_id", userId);
                sysUserRoleMapper.delete(userRoleQuery);

                // 删除用户部门关联
                QueryWrapper userDeptQuery = new QueryWrapper<>()
                        .eq("user_id", userId);
                sysUserDeptMapper.delete(userDeptQuery);

                // 删除用户岗位关联
                QueryWrapper userPostQuery = new QueryWrapper<>()
                        .eq("user_id", userId);
                sysUserPostMapper.delete(userPostQuery);

                // 设置删除时间
                SysUser deleteUser = new SysUser();
                deleteUser.setId(userId);
                deleteUser.setDeleteTime(LocalDateTime.now());
                this.updateById(deleteUser);
            }

            // 批量逻辑删除用户
            return this.removeByIds(Arrays.asList(userIds));
        } catch (BusinessException e) {
            log.error("删除用户失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除用户失败: {}", e.getMessage(), e);
            throw new BusinessException("删除用户失败: " + e.getMessage());
        }
    }

    @Override
    public boolean resetPassword(Long userId, String password) {
        // 【强制】 三员防护
        ThreeMemberConstants.assertCanManage(ThreeMemberConstants.currentOperatorRoles(), getRoleKeysByUserId(userId));
        // 等保：密码策略（复杂度，读 sys.password.* 配置——与注册/改密链路统一）
        com.aries.admin.common.util.PasswordPolicyValidator.validate(password, settingService.getAll());
        // 等保：密码历史防重（近 N 次）
        passwordLogService.validateNotRepeat(userId, password);
        SysUser oldUser = this.getById(userId);
        String oldHash = oldUser != null ? oldUser.getPassword() : null;
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(PasswordUtils.encrypt(password));
        user.setPasswordUpdateTime(LocalDateTime.now());
        boolean result = this.updateById(user);
        if (result) {
            passwordLogService.saveLog(userId, oldHash, user.getPassword());
        }
        return result;
    }

    @Override
    public boolean changeStatus(Long userId, Integer status) {
        // 【强制】 三员防护
        ThreeMemberConstants.assertCanManage(ThreeMemberConstants.currentOperatorRoles(), getRoleKeysByUserId(userId));
        SysUser user = new SysUser();
        user.setId(userId);
        user.setStatus(status);
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoles(Long userId, Long[] roleIds) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }

        // 【强制】 三员防护（规范 10.4.3）：互斥 + 越权
        java.util.List<String> operatorRoles = ThreeMemberConstants.currentOperatorRoles();
        java.util.Set<String> newRoleKeys = getRoleKeysByIds(java.util.Arrays.asList(roleIds));
        ThreeMemberConstants.assertNoConflict(newRoleKeys);
        ThreeMemberConstants.assertAssignable(operatorRoles, getRoleKeysByUserId(userId), newRoleKeys);

        try {
            // 删除用户原有角色
            QueryWrapper queryWrapper = new QueryWrapper<>()
                    .eq("user_id", userId);
            sysUserRoleMapper.delete(queryWrapper);

            // 如果没有分配角色，直接返回
            if (roleIds == null || roleIds.length == 0) {
                return true;
            }

            // 批量插入新的用户角色关联
            List<SysUserRole> userRoles = new ArrayList<>();
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setCreateBy(userId); // 当前登录用户ID，可从上下文获取
                userRoles.add(userRole);
            }

            return Db.saveBatch(userRoles);
        } catch (Exception e) {
            log.error("分配角色失败: {}", e.getMessage(), e);
            throw new BusinessException("分配角色失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignDepts(Long userId, Long[] deptIds, Long mainDeptId) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }

        try {
            // 删除用户原有部门
            QueryWrapper queryWrapper = new QueryWrapper<>()
                    .eq("user_id", userId);
            sysUserDeptMapper.delete(queryWrapper);

            // 如果没有分配部门，直接返回
            if (deptIds == null || deptIds.length == 0) {
                return true;
            }

            // 批量插入新的用户部门关联
            List<SysUserDept> userDepts = new ArrayList<>();
            for (Long deptId : deptIds) {
                SysUserDept userDept = new SysUserDept();
                userDept.setUserId(userId);
                userDept.setDeptId(deptId);

                // 设置是否主部门
                userDept.setIsMain(deptId.equals(mainDeptId) ? 1 : 0);

                userDept.setCreateBy(userId); // 当前登录用户ID，可从上下文获取
                userDepts.add(userDept);
            }

            return Db.saveBatch(userDepts);
        } catch (Exception e) {
            log.error("分配部门失败: {}", e.getMessage(), e);
            throw new BusinessException("分配部门失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPosts(Long userId, Long[] postIds) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }

        try {
            // 删除用户原有岗位
            QueryWrapper queryWrapper = new QueryWrapper<>()
                    .eq("user_id", userId);
            sysUserPostMapper.delete(queryWrapper);

            // 如果没有分配岗位，直接返回
            if (postIds == null || postIds.length == 0) {
                return true;
            }

            // 批量插入新的用户岗位关联
            List<SysUserPost> userPosts = new ArrayList<>();
            for (Long postId : postIds) {
                SysUserPost userPost = new SysUserPost();
                userPost.setUserId(userId);
                userPost.setPostId(postId);
                userPost.setCreateBy(userId); // 当前登录用户ID，可从上下文获取
                userPosts.add(userPost);
            }

            return Db.saveBatch(userPosts);
        } catch (Exception e) {
            log.error("分配岗位失败: {}", e.getMessage(), e);
            throw new BusinessException("分配岗位失败: " + e.getMessage());
        }
    }

    @Override
    public boolean updateLoginInfo(Long userId, String loginIp) {
        return sysUserMapper.updateUserLoginInfo(userId, loginIp) > 0;
    }

    @Override
    public boolean checkUsernameUnique(String username, Long userId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("username", username)
                .eq("is_deleted", 0);

        if (userId != null) {
            query.ne("id", userId);
        }

        return this.count(query) == 0;
    }

    @Override
    public boolean checkEmailUnique(String email, Long userId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("email", email)
                .eq("is_deleted", 0);

        if (userId != null) {
            query.ne("id", userId);
        }

        return this.count(query) == 0;
    }

    @Override
    public boolean checkPhoneUnique(String phone, Long userId) {
        QueryWrapper query = new QueryWrapper<>()
                .eq("phone", phone)
                .eq("is_deleted", 0);

        if (userId != null) {
            query.ne("id", userId);
        }

        return this.count(query) == 0;
    }

    @Override
    public String importUser(List<SysUser> userList, boolean updateSupport) {
        if (userList == null || userList.isEmpty()) {
            throw BusinessException.of("导入用户列表不能为空");
        }

        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (SysUser user : userList) {
            try {
                                 // 检查用户名是否已存在
                 SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
                if (existUser == null) {
                    // 新增用户
                    if (user.getPassword() != null) {
                        user.setPassword(PasswordUtils.encrypt(user.getPassword()));
                    }
                    this.save(user);
                    if (user.getPassword() != null) {
                        passwordLogService.saveLog(user.getId(), null, user.getPassword());
                        user.setPassword(null);
                    }
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、用户 ").append(user.getUsername()).append(" 导入成功");
                } else if (updateSupport) {
                    // 更新用户
                    user.setId(existUser.getId());
                    if (user.getPassword() != null) {
                        user.setPassword(PasswordUtils.encrypt(user.getPassword()));
                    }
                    this.updateById(user);
                    if (user.getPassword() != null) {
                        passwordLogService.saveLog(user.getId(), null, user.getPassword());
                        user.setPassword(null);
                    }
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、用户 ").append(user.getUsername()).append(" 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、用户 ").append(user.getUsername()).append(" 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、用户 " + user.getUsername() + " 导入失败：";
                failureMsg.append(msg).append(e.getMessage());
            }
        }

        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw BusinessException.of(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public List<SysUser> exportUser(SysUser user) {
        QueryWrapper query = new QueryWrapper<>()
                
                
                .eq("is_deleted", 0);

        if (StringUtils.hasText(user.getUsername())) {
            query.like("username", user.getUsername());
        }
        if (StringUtils.hasText(user.getNickname())) {
            query.like("nickname", user.getNickname());
        }
        if (user.getStatus() != null) {
            query.eq("status", user.getStatus());
        }

        return this.list(query);
    }

    /**
     * 更新个人用户信息
     * @param user 用户信息
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePersonalInfo(SysUser user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }

        try {
            // 1. 检查用户是否存在
            SysUser existUser = this.getById(user.getId());
            if (existUser == null) {
                throw new BusinessException("用户不存在");
            }

            // 2. 检查用户状态
            if (existUser.getStatus() == null || existUser.getStatus() == 0) {
                throw new BusinessException("用户已被禁用，无法修改个人信息");
            }

            // 3. 验证邮箱唯一性
            if (StringUtils.hasText(user.getEmail()) && !user.getEmail().equals(existUser.getEmail())) {
                if (!checkEmailUnique(user.getEmail(), user.getId())) {
                    throw new BusinessException("邮箱已存在，请使用其他邮箱");
                }
            }

            // 4. 验证手机号唯一性
            if (StringUtils.hasText(user.getPhone()) && !user.getPhone().equals(existUser.getPhone())) {
                if (!checkPhoneUnique(user.getPhone(), user.getId())) {
                    throw new BusinessException("手机号已存在，请使用其他手机号");
                }
            }

            // 5. 构建更新用户对象，只更新个人信息相关字段
            SysUser updateUser = new SysUser();
            updateUser.setId(user.getId());

            // 只更新允许修改的个人信息字段
            if (StringUtils.hasText(user.getNickname())) {
                updateUser.setNickname(user.getNickname().trim());
            }
            if (StringUtils.hasText(user.getRealName())) {
                updateUser.setRealName(user.getRealName().trim());
            }
            if (StringUtils.hasText(user.getEmail())) {
                updateUser.setEmail(user.getEmail().trim());
            }
            if (StringUtils.hasText(user.getPhone())) {
                updateUser.setPhone(user.getPhone().trim());
            }
            if (user.getGender() != null) {
                updateUser.setGender(user.getGender());
            }
            if (StringUtils.hasText(user.getAvatar())) {
                updateUser.setAvatar(user.getAvatar());
            }
            if (user.getBirthday() != null) {
                updateUser.setBirthday(user.getBirthday());
            }
            if (user.getRemark() != null) {
                updateUser.setRemark(user.getRemark());
            }

            // 设置更新时间
            updateUser.setUpdateTime(LocalDateTime.now());

            // 6. 执行更新
            boolean result = this.updateById(updateUser);

            if (result) {
                log.info("用户个人信息更新成功，用户ID：{}", user.getId());
            } else {
                log.error("用户个人信息更新失败，用户ID：{}", user.getId());
            }

            return result;

        } catch (BusinessException e) {
            log.error("更新个人信息失败：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("更新个人信息失败，用户ID：{}，错误信息：{}", user.getId(), e.getMessage(), e);
            throw new BusinessException("更新个人信息失败：" + e.getMessage());
        }
    }
    /**
     * 按角色 ID 集合解析 role_key（三员防护辅助）
     */
    private java.util.Set<String> getRoleKeysByIds(java.util.List<Long> roleIds) {
        java.util.Set<String> keys = new java.util.HashSet<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return keys;
        }
        for (com.aries.admin.module.system.entity.SysRole role : sysRoleMapper.selectBatchIds(roleIds)) {
            keys.add(role.getRoleKey());
        }
        return keys;
    }

    /**
     * 按用户 ID 解析现有 role_key（三员防护辅助）
     */
    private java.util.Set<String> getRoleKeysByUserId(Long userId) {
        java.util.List<Long> roleIds = new java.util.ArrayList<>();
        for (com.aries.admin.module.system.entity.SysUserRole ur : sysUserRoleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.aries.admin.module.system.entity.SysUserRole>().eq("user_id", userId))) {
            roleIds.add(ur.getRoleId());
        }
        return getRoleKeysByIds(roleIds);
    }
}
