package com.qingcheng.campusmarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductView {
    private Long id;
    private Long userId;
    private Long productId;
    private LocalDateTime createdAt;
}
