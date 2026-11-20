package com.aries.admin.module.system.service;

import com.aries.admin.common.context.UserContext;
import com.aries.admin.common.datatracer.annotation.DataTracerFieldDict;
import com.aries.admin.common.datatracer.annotation.DataTracerFieldLabel;
import com.aries.admin.module.system.entity.SysDataTracer;
import com.aries.admin.module.system.entity.SysUser;
import com.aries.admin.module.system.mapper.SysDataTracerMapper;
import com.aries.admin.module.system.service.ISysDictDataService;
import com.aries.admin.module.system.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 字段级数据变动记录服务（借鉴 SmartAdmin datatracer）：
 * 反射对比新旧对象中带 {@link DataTracerFieldLabel} 的字段，生成"字段名:由【旧】变更为【新】"diff 文本落库。
 *
 * @author aries
 */
@Service
@RequiredArgsConstructor
public class SysDataTracerService {

    private final SysDataTracerMapper dataTracerMapper;
    private final ISysDictDataService sysDictDataService;
    private final SysUserMapper sysUserMapper;
    private final HttpServletRequest request;

    /** 类 → 参与对比的字段列表（缓存，避免重复反射） */
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new ConcurrentHashMap<>();

    /** 记录新增 */
    public void insert(Long dataId, int type, Object newObject) {
        save(dataId, type, "新增", null, newObject);
    }

    /** 记录删除 */
    public void delete(Long dataId, int type, Object oldObject) {
        save(dataId, type, "删除", oldObject, null);
    }

    /** 记录更新（字段级 diff） */
    public void update(Long dataId, int type, Object oldObject, Object newObject) {
        save(dataId, type, buildDiff(oldObject, newObject), oldObject, newObject);
    }

    /** 分页查询（按业务数据） */
    public Page<SysDataTracer> page(Long dataId, Integer type, Integer current, Integer size) {
        return dataTracerMapper.selectPage(
                Page.of(current, size),
                new LambdaQueryWrapper<SysDataTracer>()
                        .eq(dataId != null, SysDataTracer::getDataId, dataId)
                        .eq(type != null, SysDataTracer::getType, type)
                        .orderByDesc(SysDataTracer::getId));
    }

    private void save(Long dataId, int type, String content, Object oldObject, Object newObject) {
        SysDataTracer tracer = new SysDataTracer();
        tracer.setDataId(dataId);
        tracer.setType(type);
        tracer.setContent(content);
        tracer.setDiffOld(oldObject == null ? null : renderValues(oldObject));
        tracer.setDiffNew(newObject == null ? null : renderValues(newObject));
        tracer.setUserId(UserContext.getCurrentUserId());
        tracer.setUserName(currentUserName());
        tracer.setIp(currentIp());
        tracer.setCreateTime(LocalDateTime.now());
        tracer.setUpdateTime(LocalDateTime.now());
        tracer.setIsDeleted(0);
        dataTracerMapper.insert(tracer);
    }

    /** 生成字段级 diff 文本（同类型对象才比较） */
    private String buildDiff(Object oldObject, Object newObject) {
        if (oldObject == null || newObject == null
                || oldObject.getClass() != newObject.getClass()) {
            return "";
        }
        List<String> changes = new ArrayList<>();
        for (Field field : fieldsOf(oldObject.getClass())) {
            try {
                Object oldValue = fieldValue(oldObject, field);
                Object newValue = fieldValue(newObject, field);
                String oldStr = oldValue == null ? "" : String.valueOf(oldValue);
                String newStr = newValue == null ? "" : String.valueOf(newValue);
                if (!oldStr.equals(newStr)) {
                    changes.add(displayName(field) + ":由【" + oldStr + "】变更为【" + newStr + "】");
                }
            } catch (Exception ignore) {
                // 单个字段取值失败跳过
            }
        }
        return changes.isEmpty() ? "" : String.join("<br/>", changes);
    }

    /** 类的 @DataTracerFieldLabel 字段（含父类，缓存） */
    private List<Field> fieldsOf(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, cls -> {
            List<Field> result = new ArrayList<>();
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.isAnnotationPresent(DataTracerFieldLabel.class)) {
                        f.setAccessible(true);
                        // 字段展示名
                        result.add(f);
                    }
                }
            }
            return result;
        });
    }

    /** 取字段展示值（Dict 注解翻译字典值；空值返回空串） */
    private String fieldValue(Object object, Field field) throws Exception {
        Object value = new PropertyDescriptor(field.getName(), object.getClass()).getReadMethod().invoke(object);
        if (value == null) {
            return "";
        }
        DataTracerFieldDict dict = field.getAnnotation(DataTracerFieldDict.class);
        if (dict != null) {
            String target = String.valueOf(value);
            String label = sysDictDataService.selectByDictType(dict.dictType()).stream()
                    .filter(d -> target.equals(d.getDictValue()))
                    .map(d -> d.getDictLabel()).findFirst().orElse(null);
            return label != null ? label : target;
        }
        return String.valueOf(value);
    }

    /** 全量快照文本（供前端 diff 对照） */
    private String renderValues(Object object) {
        List<String> lines = new ArrayList<>();
        for (Field field : fieldsOf(object.getClass())) {
            try {
                String value = fieldValue(object, field);
                lines.add(displayName(field) + " = " + value);
            } catch (Exception ignore) {
                // 跳过
            }
        }
        return String.join("\n", lines);
    }

    private String currentUserName() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) return null;
            SysUser user = sysUserMapper.selectById(userId);
            return user != null ? user.getUsername() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** 字段展示名（@DataTracerFieldLabel.value） */
    private String displayName(Field field) {
        DataTracerFieldLabel label = field.getAnnotation(DataTracerFieldLabel.class);
        return label != null ? label.value() : field.getName();
    }

    private String currentIp() {
        try {
            return request != null ? request.getRemoteAddr() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
