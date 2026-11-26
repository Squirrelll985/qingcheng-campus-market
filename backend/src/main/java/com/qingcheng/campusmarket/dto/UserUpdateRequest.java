package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class UserUpdateRequest {
    @NotBlank(message = "昵称不能为空")
    @Size(max = 20, message = "昵称不能超过 20 个字符")
    private String nickname;
    private String avatar;
    private String studentNo;
    private String school;
    private String college;
    private String phone;
    @Email(message = "邮箱格式不正确")
    private String email;
}
