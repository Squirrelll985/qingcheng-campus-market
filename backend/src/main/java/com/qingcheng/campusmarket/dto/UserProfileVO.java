package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfileVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String studentNo;
    private String school;
    private String college;
    private String phone;
    private String email;
    private Integer studentVerified;
    private Integer creditScore;
    private String role;
    private LocalDateTime createdAt;
    private Integer onSaleCount;
    private Integer soldCount;
    private Integer reviewCount;
    private Double averageRating;
}
