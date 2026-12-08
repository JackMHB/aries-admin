package com.aries.admin.module.system.service.impl;

import lombok.RequiredArgsConstructor;

import com.aries.admin.module.system.entity.SysOperLog;
import com.aries.admin.module.system.mapper.SysOperLogMapper;
import com.aries.admin.module.system.service.ISysOperLogService;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;



/**
 * 系统操作日志Service实现类
 * 继承 BaseServiceImpl 获得更多便捷方法
 *
 * @author Aries
 */
@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl extends BaseServiceImpl<SysOperLog> implements ISysOperLogService {

    
    private final SysOperLogMapper sysOperLogMapper;

    @Override
    public Page<SysOperLog> selectOperLogPage(Page<SysOperLog> page, SysOperLog operLog) {
        QueryWrapper query = new QueryWrapper<>()
                
                ;

        if (StringUtils.hasText(operLog.getOperName())) {
            query.like("oper_name", operLog.getOperName());
        }
        if (StringUtils.hasText(operLog.getTitle())) {
            query.like("title", operLog.getTitle());
        }
        if (operLog.getBusinessType() != null) {
            query.eq("business_type", operLog.getBusinessType());
        }
        if (operLog.getStatus() != null) {
            query.eq("status", operLog.getStatus());
        }
        if (StringUtils.hasText(operLog.getOperIp())) {
            query.like("oper_ip", operLog.getOperIp());
        }

        query.orderByDesc("oper_time");

        return this.page(page, query);
    }

    @Override
    public List<SysOperLog> selectByOperName(String operName) {
        return sysOperLogMapper.selectByOperName(operName);
    }

    @Override
    public List<SysOperLog> selectByBusinessType(Integer businessType) {
        return sysOperLogMapper.selectByBusinessType(businessType);
    }

    @Override
    public List<SysOperLog> selectByStatus(Integer status) {
        return sysOperLogMapper.selectByStatus(status);
    }

    @Override
    public List<SysOperLog> selectByOperIp(String operIp) {
        return sysOperLogMapper.selectByOperIp(operIp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertOperLog(SysOperLog operLog) {
        return this.save(operLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOperLogs(Long[] operLogIds) {
        return this.removeByIds(Arrays.asList(operLogIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cleanOperLog() {
        // 使用原生SQL来执行清空操作，避免MyBatis-Flex的全表操作限制
        return sysOperLogMapper.cleanOperLog() > 0;
    }

    @Override
    public List<SysOperLog> exportOperLog(SysOperLog operLog) {
        QueryWrapper query = new QueryWrapper<>()
                
                ;

        if (StringUtils.hasText(operLog.getTitle())) {
            query.like("title", operLog.getTitle());
        }
        if (StringUtils.hasText(operLog.getOperName())) {
            query.like("oper_name", operLog.getOperName());
        }
        if (operLog.getBusinessType() != null) {
            query.eq("business_type", operLog.getBusinessType());
        }
        if (operLog.getStatus() != null) {
            query.eq("status", operLog.getStatus());
        }
        if (StringUtils.hasText(operLog.getOperIp())) {
            query.like("oper_ip", operLog.getOperIp());
        }

        query.orderByDesc("oper_time");

        return this.list(query);
    }
}
