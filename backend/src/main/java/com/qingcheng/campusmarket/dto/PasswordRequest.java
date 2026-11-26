package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class PasswordRequest {
    @NotBlank(message = "请输入原密码")
    private String oldPassword;
    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 24, message = "新密码长度为 6-24 位")
    private String newPassword;
}
