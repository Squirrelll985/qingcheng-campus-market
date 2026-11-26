package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AdminStatsVO {
    private Long userCount;
    private Long productCount;
    private Long onSaleCount;
    private Long orderCount;
    private Long todayOrderCount;
    private Long pendingOrderCount;
    private Long messageCount;
    private BigDecimal totalAmount;
    private BigDecimal todayAmount;
    private List<CategoryStat> categoryStats;
    private List<DailyStat> dailyStats;
}
