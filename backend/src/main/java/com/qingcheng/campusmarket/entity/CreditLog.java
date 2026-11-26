package com.qingcheng.campusmarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreditLog {
    private Long id;
    private Long userId;
    private Long orderId;
    private Integer changeValue;
    private String reason;
    private LocalDateTime createdAt;
}
