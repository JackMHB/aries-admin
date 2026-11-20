package com.aries.admin.module.system.dto;

import com.aries.admin.common.datatracer.annotation.DataTracerFieldDict;
import com.aries.admin.common.datatracer.annotation.DataTracerFieldLabel;
import com.aries.admin.module.system.entity.SysUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Data;

/**
 * 用户变更留痕快照（datatracer 专用）：经 Jackson 序列化转换——
 * 手机号/邮箱按 @DataMasking 注解自动脱敏，**真实值永不入留痕**。
 * 仅保留参与 diff 的展示字段（与 SysUser 上的 @DataTracerFieldLabel 对应）。
 *
 * @author aries
 */
@Data
public class UserTraceSnapshot {

    @DataTracerFieldLabel("昵称")
    private String nickname;

    @DataTracerFieldLabel("真实姓名")
    private String realName;

    @DataTracerFieldLabel("性别")
    @DataTracerFieldDict(dictType = "sys_user_sex")
    private String gender;

    @DataTracerFieldLabel("手机号")
    private String phone;

    @DataTracerFieldLabel("邮箱")
    private String email;

    @DataTracerFieldLabel("状态")
    @DataTracerFieldDict(dictType = "sys_normal_disable")
    private String status;

    @DataTracerFieldLabel("备注")
    private String remark;

    /**
     * 从用户实体转脱敏快照：走 Jackson 序列化（@DataMasking 生效）再取字段
     */
    public static UserTraceSnapshot from(SysUser user, ObjectMapper mapper) {
        UserTraceSnapshot snapshot = new UserTraceSnapshot();
        if (user == null) {
            return snapshot;
        }
        try {
            JsonNode tree = mapper.readTree(mapper.writeValueAsString(user));
            snapshot.setNickname(text(tree, "nickname"));
            snapshot.setRealName(text(tree, "realName"));
            snapshot.setGender(text(tree, "gender"));
            snapshot.setPhone(text(tree, "phone"));
            snapshot.setEmail(text(tree, "email"));
            snapshot.setStatus(text(tree, "status"));
            snapshot.setRemark(text(tree, "remark"));
        } catch (Exception e) {
            // 转换失败返回空快照，不阻断业务
        }
        return snapshot;
    }

    private static String text(JsonNode tree, String field) {
        JsonNode node = tree.get(field);
        return node == null || node.isNull() ? "" : node.asText();
    }
}
