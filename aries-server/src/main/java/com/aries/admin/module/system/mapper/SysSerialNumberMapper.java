package com.aries.admin.module.system.mapper;

import com.aries.admin.framework.base.mapper.BasePlusMapper;
import com.aries.admin.module.system.entity.SysSerialNumber;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * 单号生成规则 Mapper：领号走悲观行锁（FOR UPDATE），保证并发下不重号。
 *
 * @author aries
 */
@Mapper
public interface SysSerialNumberMapper extends BasePlusMapper<SysSerialNumber> {

    /** 锁定规则行（领号事务内调用） */
    @Select("SELECT * FROM sys_serial_number WHERE business_name = #{businessName} AND is_deleted = 0 FOR UPDATE")
    SysSerialNumber selectByBusinessNameForUpdate(@Param("businessName") String businessName);

    /** 回写领号状态 */
    @Update("UPDATE sys_serial_number SET last_number = #{lastNumber}, last_time = #{lastTime} WHERE id = #{id}")
    int updateLastNumber(@Param("id") Long id, @Param("lastNumber") Long lastNumber,
            @Param("lastTime") LocalDateTime lastTime);
}
