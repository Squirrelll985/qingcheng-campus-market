package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.entity.Favorite;
import org.apache.ibatis.annotations.Param;

public interface FavoriteMapper {

    int count(@Param("userId") Long userId, @Param("productId") Long productId);

    int insert(Favorite favorite);

    int delete(@Param("userId") Long userId, @Param("productId") Long productId);
}
