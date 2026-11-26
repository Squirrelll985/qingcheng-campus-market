package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long productId;
    private String productTitle;
    private String productCover;
    private BigDecimal amount;
    private String status;
    private String remark;
    private String cancelReason;
    private String tradeLocation;
    private String deliveryMethod;
    private Long buyerId;
    private String buyerNickname;
    private Long sellerId;
    private String sellerNickname;
    private Integer buyerConfirmed;
    private Integer sellerConfirmed;
    private Boolean reviewed;
    private LocalDateTime confirmedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
}
