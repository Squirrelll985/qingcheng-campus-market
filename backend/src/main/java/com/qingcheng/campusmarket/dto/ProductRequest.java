package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductRequest {
    @NotBlank(message = "请填写商品标题")
    @Size(min = 2, max = 60, message = "标题长度为 2-60 个字符")
    private String title;

    @NotBlank(message = "请填写商品描述")
    @Size(min = 5, max = 1000, message = "描述长度为 5-1000 个字符")
    private String description;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    @NotNull(message = "请填写价格")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotBlank(message = "请选择成色")
    private String conditionLevel;

    @NotBlank(message = "请填写交易地点")
    @Size(max = 60, message = "交易地点不能超过 60 个字符")
    private String tradeLocation;

    @NotNull(message = "请至少上传一张商品图片")
    @Size(min = 1, max = 6, message = "商品图片为 1-6 张")
    private List<String> images;
}
