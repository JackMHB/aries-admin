package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysLoginInfo;
import com.aries.admin.common.util.UserAgentUtils;
import com.aries.admin.module.system.mapper.SysLoginInfoMapper;
import com.aries.admin.module.system.service.ISysLoginInfoService;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;



/**
 * 系统登录日志Service实现类
 * 继承 BaseServiceImpl 获得更多便捷方法
 *
 * @author Aries
 */
@Service
@RequiredArgsConstructor
public class SysLoginInfoServiceImpl extends BaseServiceImpl<SysLoginInfo> implements ISysLoginInfoService {

    
    private final SysLoginInfoMapper sysLoginInfoMapper;

    @Override
    public Page<SysLoginInfo> selectLoginInfoPage(Page<SysLoginInfo> page, SysLoginInfo loginInfo) {
        return selectLoginInfoPage(page, loginInfo, null);
    }

    @Override
    public Page<SysLoginInfo> selectLoginInfoPage(Page<SysLoginInfo> page, SysLoginInfo loginInfo, String logType) {
        QueryWrapper query = new QueryWrapper<>()

                ;

        if (StringUtils.hasText(loginInfo.getUserName())) {
            query.like("user_name", loginInfo.getUserName());
        }
        if (StringUtils.hasText(loginInfo.getStatus())) {
            query.eq("status", loginInfo.getStatus());
        }
        if (StringUtils.hasText(loginInfo.getIpaddr())) {
            query.like("ipaddr", loginInfo.getIpaddr());
        }
        if (StringUtils.hasText(loginInfo.getLoginLocation())) {
            query.like("login_location", loginInfo.getLoginLocation());
        }

        // 日志类型过滤：logout=登出日志(msg 以"退出"开头)，login=登录日志(其余)
        if ("logout".equals(logType)) {
            query.likeRight("msg", "退出");
        } else if ("login".equals(logType)) {
            query.notLikeRight("msg", "退出");
        }

        query.orderByDesc("login_time");

        return this.page(page, query);
    }

    @Override
    public List<SysLoginInfo> selectByUserName(String userName) {
        return sysLoginInfoMapper.selectByUserName(userName);
    }

    @Override
    public List<SysLoginInfo> selectByStatus(String status) {
        return sysLoginInfoMapper.selectByStatus(status);
    }

    @Override
    public List<SysLoginInfo> selectByIpaddr(String ipaddr) {
        return sysLoginInfoMapper.selectByIpaddr(ipaddr);
    }

    @Override
    public List<SysLoginInfo> selectByLoginLocation(String loginLocation) {
        return sysLoginInfoMapper.selectByLoginLocation(loginLocation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertLoginInfo(SysLoginInfo loginInfo) {
        return this.save(loginInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteLoginInfos(Long[] loginInfoIds) {
        return this.removeByIds(Arrays.asList(loginInfoIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cleanLoginInfo() {
        // 使用原生SQL来执行清空操作，避免MyBatis-Flex的全表操作限制
        return sysLoginInfoMapper.cleanLoginInfo() > 0;
    }

    @Override
    public List<SysLoginInfo> exportLoginInfo(SysLoginInfo loginInfo) {
        QueryWrapper query = new QueryWrapper<>()
                
                ;

        if (StringUtils.hasText(loginInfo.getUserName())) {
            query.like("user_name", loginInfo.getUserName());
        }
        if (StringUtils.hasText(loginInfo.getStatus())) {
            query.eq("status", loginInfo.getStatus());
        }
        if (StringUtils.hasText(loginInfo.getIpaddr())) {
            query.like("ipaddr", loginInfo.getIpaddr());
        }
        if (StringUtils.hasText(loginInfo.getLoginLocation())) {
            query.like("login_location", loginInfo.getLoginLocation());
        }

        query.orderByDesc("login_time");

        return this.list(query);
    }

    @Override
    public void recordLoginInfo(String username, String status, String message, String ipaddr) {
        try {
            // 尝试从当前请求中获取设备信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
                String browser = UserAgentUtils.getBrowser(request);
                String os = UserAgentUtils.getOperatingSystem(request);
                String location = UserAgentUtils.getLocationByIp(ipaddr);

                recordLoginInfo(username, status, message, ipaddr, browser, os, location);
            } else {
                // 如果无法获取请求信息，使用简化版本
                recordLoginInfo(username, status, message, ipaddr, "Unknown", "Unknown", "未知位置");
            }
        } catch (Exception e) {
            // 记录日志失败不应该影响主业务，只记录错误日志
            System.err.println("记录登录日志失败: " + e.getMessage());
        }
    }

    @Override
    public void recordLoginInfo(String username, String status, String message, String ipaddr,
                                String browser, String os, String location) {
        try {
            SysLoginInfo loginInfo = new SysLoginInfo();
            loginInfo.setUserName(username);
            loginInfo.setStatus(status);
            loginInfo.setMsg(message);
            loginInfo.setIpaddr(ipaddr);
            loginInfo.setBrowser(browser);
            loginInfo.setOs(os);
            loginInfo.setLoginLocation(location);

            this.save(loginInfo);
        } catch (Exception e) {
            // 记录日志失败不应该影响主业务，只记录错误日志
            System.err.println("记录登录日志失败: " + e.getMessage());
        }
    }
}
