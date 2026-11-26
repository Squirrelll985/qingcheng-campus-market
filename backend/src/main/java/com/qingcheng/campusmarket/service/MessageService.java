package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.config.RateLimitService;
import com.qingcheng.campusmarket.dto.MessageVO;
import com.qingcheng.campusmarket.entity.Product;
import com.qingcheng.campusmarket.entity.ProductMessage;
import com.qingcheng.campusmarket.mapper.MessageMapper;
import com.qingcheng.campusmarket.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper messageMapper;
    private final ProductMapper productMapper;
    private final RateLimitService rateLimitService;

    @Value("${app.rate-limit.comment-seconds:60}")
    private int commentSeconds;

    public List<MessageVO> list(Long productId) {
        return messageMapper.listByProduct(productId);
    }

    @Transactional
    public MessageVO create(Long userId, Long productId, Long parentId, String content) {
        Product product = productMapper.findById(productId);
        if (product == null || "DELETED".equals(product.getStatus())) {
            throw new BizException(404, "商品不存在");
        }
        String text = content == null ? "" : content.trim();
        if (text.length() < 1 || text.length() > 300) {
            throw new BizException("留言内容为 1-300 个字符");
        }
        if (parentId != null) {
            ProductMessage parent = messageMapper.findById(parentId);
            if (parent == null || !parent.getProductId().equals(productId)) {
                throw new BizException("回复的留言不存在");
            }
        }
        rateLimitService.check("comment:" + userId, commentSeconds);
        ProductMessage message = new ProductMessage();
        message.setProductId(productId);
        message.setUserId(userId);
        message.setParentId(parentId);
        message.setContent(text);
        message.setStatus(1);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
        return messageMapper.listByProduct(productId).stream()
                .filter(item -> item.getId().equals(message.getId()))
                .findFirst()
                .orElse(null);
    }
}
