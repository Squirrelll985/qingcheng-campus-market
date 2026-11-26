package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DailyStat {
    private String date;
    private Long orderCount;
    private BigDecimal amount;
}
