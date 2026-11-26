package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.dto.ReviewRequest;
import com.qingcheng.campusmarket.dto.ReviewVO;
import com.qingcheng.campusmarket.entity.CreditLog;
import com.qingcheng.campusmarket.entity.Review;
import com.qingcheng.campusmarket.entity.TradeOrder;
import com.qingcheng.campusmarket.mapper.ConfigMapper;
import com.qingcheng.campusmarket.mapper.CreditLogMapper;
import com.qingcheng.campusmarket.mapper.OrderMapper;
import com.qingcheng.campusmarket.mapper.ReviewMapper;
import com.qingcheng.campusmarket.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final CreditLogMapper creditLogMapper;
    private final ConfigMapper configMapper;

    @Transactional
    public ReviewVO create(Long reviewerId, ReviewRequest request) {
        TradeOrder order = orderMapper.findById(request.getOrderId());
        if (order == null) {
            throw new BizException(404, "订单不存在");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BizException("交易完成后才可以评价");
        }
        boolean isBuyer = order.getBuyerId().equals(reviewerId);
        boolean isSeller = order.getSellerId().equals(reviewerId);
        if (!isBuyer && !isSeller) {
            throw new BizException(403, "无权评价该订单");
        }
        if (reviewMapper.findByOrderAndReviewer(order.getId(), reviewerId) != null) {
            throw new BizException("你已经评价过这笔订单");
        }
        Long revieweeId = isBuyer ? order.getSellerId() : order.getBuyerId();
        Review review = new Review();
        review.setOrderId(order.getId());
        review.setProductId(order.getProductId());
        review.setReviewerId(reviewerId);
        review.setRevieweeId(revieweeId);
        review.setRating(request.getRating());
        review.setTags(request.getTags());
        review.setContent(request.getContent());
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);

        int delta;
        if (request.getRating() >= 4) {
            delta = getConfigInt("credit.good", 2);
        } else if (request.getRating() == 3) {
            delta = getConfigInt("credit.neutral", 0);
        } else {
            delta = getConfigInt("credit.bad", -3);
        }
        if (delta != 0) {
            userMapper.updateCredit(revieweeId, delta);
            CreditLog log = new CreditLog();
            log.setUserId(revieweeId);
            log.setOrderId(order.getId());
            log.setChangeValue(delta);
            log.setReason("订单评价信用变动");
            log.setCreatedAt(LocalDateTime.now());
            creditLogMapper.insert(log);
        }
        return reviewMapper.listByUser(revieweeId).stream()
                .filter(item -> item.getId().equals(review.getId()))
                .findFirst()
                .orElse(null);
    }

    public List<ReviewVO> listByProduct(Long productId) {
        return reviewMapper.listByProduct(productId);
    }

    public List<ReviewVO> listByUser(Long userId) {
        return reviewMapper.listByUser(userId);
    }

    private int getConfigInt(String key, int defaultValue) {
        try {
            com.qingcheng.campusmarket.entity.SystemConfig config = configMapper.findByKey(key);
            if (config != null) {
                return Integer.parseInt(config.getConfigValue());
            }
        } catch (Exception ignored) {
            // 配置错误时使用保守默认值，不阻断评价流程
        }
        return defaultValue;
    }
}
