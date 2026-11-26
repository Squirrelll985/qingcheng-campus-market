package com.qingcheng.campusmarket.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private Long sellerId;
    private Long categoryId;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String conditionLevel;
    private String tradeLocation;
    private String status;
    private Integer viewCount;
    private Integer favoriteCount;
    private String searchText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
