package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.dto.OrderVO;
import com.qingcheng.campusmarket.entity.TradeOrder;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderMapper {

    int insert(TradeOrder order);

    TradeOrder findById(@Param("id") Long id);

    OrderVO findVO(@Param("id") Long id, @Param("userId") Long userId);

    List<OrderVO> list(@Param("userId") Long userId,
                       @Param("role") String role,
                       @Param("status") String status,
                       @Param("offset") int offset,
                       @Param("limit") int limit);

    long count(@Param("userId") Long userId,
               @Param("role") String role,
               @Param("status") String status);

    int sellerConfirm(@Param("id") Long id, @Param("sellerId") Long sellerId);

    int buyerConfirm(@Param("id") Long id, @Param("buyerId") Long buyerId);

    int sellerConfirmTrade(@Param("id") Long id, @Param("sellerId") Long sellerId);

    int complete(@Param("id") Long id, @Param("now") LocalDateTime now);

    int cancel(@Param("id") Long id, @Param("reason") String reason, @Param("now") LocalDateTime now);

    int countRecentByBuyer(@Param("buyerId") Long buyerId, @Param("since") LocalDateTime since);
}
