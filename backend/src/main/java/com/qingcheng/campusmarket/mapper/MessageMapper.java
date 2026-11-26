package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.dto.MessageVO;
import com.qingcheng.campusmarket.entity.ProductMessage;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageMapper {

    int insert(ProductMessage message);

    ProductMessage findById(@Param("id") Long id);

    List<MessageVO> listByProduct(@Param("productId") Long productId);

    int countRecent(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
