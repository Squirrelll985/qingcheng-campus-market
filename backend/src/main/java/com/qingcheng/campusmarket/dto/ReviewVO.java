package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewVO {
    private Long id;
    private Long orderId;
    private Long productId;
    private String productTitle;
    private Long reviewerId;
    private String reviewerNickname;
    private String reviewerAvatar;
    private Long revieweeId;
    private String revieweeNickname;
    private Integer rating;
    private String tags;
    private String content;
    private LocalDateTime createdAt;
}
