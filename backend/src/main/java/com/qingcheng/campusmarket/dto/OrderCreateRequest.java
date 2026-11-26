package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class OrderCreateRequest {
    @NotNull(message = "请选择商品")
    private Long productId;

    @Size(max = 200, message = "留言不能超过 200 个字符")
    private String remark;

    @Size(max = 60, message = "交易地点不能超过 60 个字符")
    private String tradeLocation;

    @Size(max = 20, message = "交付方式参数不正确")
    private String deliveryMethod;
}
