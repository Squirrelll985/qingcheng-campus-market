package com.qingcheng.campusmarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Review {
    private Long id;
    private Long orderId;
    private Long productId;
    private Long reviewerId;
    private Long revieweeId;
    private Integer rating;
    private String tags;
    private String content;
    private LocalDateTime createdAt;
}
