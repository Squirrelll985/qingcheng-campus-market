package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.common.PageResult;
import com.qingcheng.campusmarket.config.RateLimitService;
import com.qingcheng.campusmarket.dto.OrderCreateRequest;
import com.qingcheng.campusmarket.dto.OrderVO;
import com.qingcheng.campusmarket.entity.Product;
import com.qingcheng.campusmarket.entity.TradeOrder;
import com.qingcheng.campusmarket.mapper.OrderMapper;
import com.qingcheng.campusmarket.mapper.ProductMapper;
import com.qingcheng.campusmarket.util.OrderNoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final RateLimitService rateLimitService;

    @Value("${app.rate-limit.order-seconds:60}")
    private int orderLimitSeconds;

    @Transactional
    public OrderVO create(Long buyerId, OrderCreateRequest request) {
        Product product = productMapper.findById(request.getProductId());
        if (product == null || !"ON_SALE".equals(product.getStatus())) {
            throw new BizException("商品已下架或正在交易中");
        }
        if (product.getSellerId().equals(buyerId)) {
            throw new BizException("不能购买自己发布的商品");
        }
        rateLimitService.check("order:" + buyerId, orderLimitSeconds);
        int locked = productMapper.lockProduct(product.getId());
        if (locked == 0) {
            throw new BizException("商品已被其他同学抢先下单");
        }
        LocalDateTime now = LocalDateTime.now();
        TradeOrder order = new TradeOrder();
        order.setOrderNo(OrderNoUtil.next());
        order.setProductId(product.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setAmount(product.getPrice());
        order.setStatus("PENDING_CONFIRM");
        order.setRemark(request.getRemark());
        order.setTradeLocation(request.getTradeLocation() == null || request.getTradeLocation().trim().isEmpty()
                ? product.getTradeLocation() : request.getTradeLocation().trim());
        String deliveryMethod = request.getDeliveryMethod() == null ? "OFFLINE" : request.getDeliveryMethod().trim();
        if (!"OFFLINE".equals(deliveryMethod) && !"ONLINE".equals(deliveryMethod)) {
            throw new BizException("交付方式参数不正确");
        }
        order.setDeliveryMethod(deliveryMethod);
        order.setBuyerConfirmed(0);
        order.setSellerConfirmed(0);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orderMapper.insert(order);
        return orderMapper.findVO(order.getId(), buyerId);
    }

    public PageResult<OrderVO> list(Long userId, String role, String status, int page, int pageSize) {
        if (!"buyer".equals(role) && !"seller".equals(role)) {
            throw new BizException("订单角色参数不正确");
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 50);
        int offset = (safePage - 1) * safeSize;
        List<OrderVO> records = orderMapper.list(userId, role, status, offset, safeSize);
        long total = orderMapper.count(userId, role, status);
        return PageResult.of(records, total, safePage, safeSize);
    }

    public OrderVO detail(Long id, Long userId) {
        TradeOrder order = getOrder(id);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BizException(403, "无权查看该订单");
        }
        return orderMapper.findVO(id, userId);
    }

    @Transactional
    public OrderVO sellerConfirm(Long orderId, Long sellerId) {
        TradeOrder order = getOrder(orderId);
        if (!order.getSellerId().equals(sellerId)) {
            throw new BizException(403, "只有卖家可以确认接单");
        }
        if (!"PENDING_CONFIRM".equals(order.getStatus())) {
            throw new BizException("当前订单状态不能确认接单");
        }
        int rows = orderMapper.sellerConfirm(orderId, sellerId);
        if (rows == 0) {
            throw new BizException("订单状态已发生变化，请刷新后重试");
        }
        return orderMapper.findVO(orderId, sellerId);
    }

    @Transactional
    public OrderVO confirmTrade(Long orderId, Long userId) {
        TradeOrder order = getOrder(orderId);
        if ("COMPLETED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new BizException("订单已结束，不能重复确认");
        }
        if (!"PENDING_TRADE".equals(order.getStatus())) {
            throw new BizException("卖家确认接单后，双方才能确认交易");
        }
        if (order.getBuyerId().equals(userId)) {
            if (orderMapper.buyerConfirm(orderId, userId) == 0 && order.getBuyerConfirmed() == 0) {
                throw new BizException("当前状态不能确认，请刷新后重试");
            }
        } else if (order.getSellerId().equals(userId)) {
            if (orderMapper.sellerConfirmTrade(orderId, userId) == 0 && order.getSellerConfirmed() == 0) {
                throw new BizException("当前状态不能确认，请刷新后重试");
            }
        } else {
            throw new BizException(403, "无权操作该订单");
        }
        TradeOrder latest = orderMapper.findById(orderId);
        if (latest.getBuyerConfirmed() == 1 && latest.getSellerConfirmed() == 1) {
            LocalDateTime now = LocalDateTime.now();
            if (orderMapper.complete(orderId, now) > 0) {
                productMapper.markSold(latest.getProductId());
            }
        }
        return orderMapper.findVO(orderId, userId);
    }

    @Transactional
    public void cancel(Long orderId, Long userId, String reason) {
        TradeOrder order = getOrder(orderId);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BizException(403, "无权操作该订单");
        }
        if (!"PENDING_CONFIRM".equals(order.getStatus()) && !"PENDING_TRADE".equals(order.getStatus())) {
            throw new BizException("当前订单状态不能取消");
        }
        int rows = orderMapper.cancel(orderId, reason, LocalDateTime.now());
        if (rows == 0) {
            throw new BizException("订单状态已发生变化，请刷新后重试");
        }
        productMapper.releaseProduct(order.getProductId());
    }

    public TradeOrder getOrder(Long id) {
        TradeOrder order = orderMapper.findById(id);
        if (order == null) {
            throw new BizException(404, "订单不存在");
        }
        return order;
    }
}
