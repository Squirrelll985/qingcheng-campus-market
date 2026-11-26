package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class CancelOrderRequest {
    @NotBlank(message = "请填写取消原因")
    @Size(max = 100, message = "取消原因不能超过 100 个字符")
    private String reason;
}
