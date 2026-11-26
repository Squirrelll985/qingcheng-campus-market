package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.dto.ProductQuery;
import com.qingcheng.campusmarket.dto.ProductVO;
import com.qingcheng.campusmarket.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {

    int insert(Product product);

    int update(Product product);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    Product findById(@Param("id") Long id);

    ProductVO findVO(@Param("id") Long id, @Param("viewerId") Long viewerId);

    List<ProductVO> list(ProductQuery query);

    long count(ProductQuery query);

    List<ProductVO> hot(@Param("limit") int limit);

    List<ProductVO> recommend(@Param("userId") Long userId, @Param("limit") int limit);

    List<ProductVO> favorites(@Param("userId") Long userId,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    long countFavorites(@Param("userId") Long userId);

    int lockProduct(@Param("id") Long id);

    int releaseProduct(@Param("id") Long id);

    int markSold(@Param("id") Long id);

    int incrementView(@Param("id") Long id);

    int incrementFavorite(@Param("id") Long id);

    int decrementFavorite(@Param("id") Long id);

    long countBySeller(@Param("sellerId") Long sellerId, @Param("status") String status);
}
