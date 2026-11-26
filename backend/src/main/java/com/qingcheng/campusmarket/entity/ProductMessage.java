package com.qingcheng.campusmarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductMessage {
    private Long id;
    private Long productId;
    private Long userId;
    private Long parentId;
    private String content;
    private Integer status;
    private LocalDateTime createdAt;
}
