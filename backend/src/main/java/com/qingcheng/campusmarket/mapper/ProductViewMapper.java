package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.entity.ProductView;

public interface ProductViewMapper {

    int insert(ProductView view);

    int countRecent(ProductView view);
}
