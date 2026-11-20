package com.aries.admin.common.request;

import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/**
 * 个人信息更新请求
 *
 * @author Aries
 */
@Data
public class UpdateProfileRequest {

    private String nickname;

    private String realName;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private Integer gender;

    private String avatar;

    private LocalDate birthday;

    private String remark;
} 
