package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.dto.ReviewVO;
import com.qingcheng.campusmarket.entity.Review;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReviewMapper {

    int insert(Review review);

    Review findByOrderAndReviewer(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);

    List<ReviewVO> listByProduct(@Param("productId") Long productId);

    List<ReviewVO> listByUser(@Param("userId") Long userId);

    long countByUser(@Param("userId") Long userId);

    Double averageByUser(@Param("userId") Long userId);
}
