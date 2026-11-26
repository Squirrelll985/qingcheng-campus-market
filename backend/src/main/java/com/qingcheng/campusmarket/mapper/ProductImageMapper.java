package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.entity.ProductImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductImageMapper {

    int batchInsert(@Param("productId") Long productId, @Param("images") List<String> images);

    int deleteByProductId(@Param("productId") Long productId);

    List<String> listUrls(@Param("productId") Long productId);

    List<ProductImage> listByProductId(@Param("productId") Long productId);
}
