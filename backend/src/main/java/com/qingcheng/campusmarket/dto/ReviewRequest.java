package com.qingcheng.campusmarket.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class ReviewRequest {
    @NotNull(message = "请选择订单")
    private Long orderId;

    @NotNull(message = "请选择评分")
    @Min(value = 1, message = "评分最低为 1 分")
    @Max(value = 5, message = "评分最高为 5 分")
    private Integer rating;

    @Size(max = 60, message = "标签不能超过 60 个字符")
    private String tags;

    @Size(max = 300, message = "评价内容不能超过 300 个字符")
    private String content;
}
