package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductVO {
    private Long id;
    private Long sellerId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String conditionLevel;
    private String tradeLocation;
    private String status;
    private Integer viewCount;
    private Integer favoriteCount;
    private String cover;
    private List<String> images;
    private Boolean favorited;
    private String sellerNickname;
    private String sellerAvatar;
    private Integer sellerCredit;
    private Integer sellerVerified;
    private LocalDateTime createdAt;
}
