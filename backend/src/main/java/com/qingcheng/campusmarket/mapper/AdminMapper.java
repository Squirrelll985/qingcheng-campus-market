package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.dto.CategoryStat;
import com.qingcheng.campusmarket.dto.DailyStat;
import com.qingcheng.campusmarket.dto.OrderVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface AdminMapper {

    long countUsers();

    long countProducts();

    long countOnSale();

    long countOrders();

    long countTodayOrders();

    long countPendingOrders();

    long countMessages();

    BigDecimal sumCompletedAmount();

    BigDecimal sumTodayAmount();

    List<CategoryStat> categoryStats();

    List<DailyStat> dailyStats(@Param("days") int days);

    List<OrderVO> listOrders(@Param("keyword") String keyword,
                             @Param("status") String status,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    long countOrdersForAdmin(@Param("keyword") String keyword, @Param("status") String status);
}
