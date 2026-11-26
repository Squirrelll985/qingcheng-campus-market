package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ProductStatusRequest {
    @NotBlank(message = "请选择商品状态")
    private String status;
}
