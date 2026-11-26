package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class RegisterRequest {
    @NotBlank(message = "请输入用户名")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]{3,19}$", message = "用户名为 4-20 位字母、数字或下划线，且以字母开头")
    private String username;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 24, message = "密码长度为 6-24 位")
    private String password;

    @NotBlank(message = "请输入昵称")
    @Size(max = 20, message = "昵称不能超过 20 个字符")
    private String nickname;

    private String studentNo;
    private String school;
    private String college;
    private String phone;
    private String email;
}
