package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.entity.Category;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CategoryMapper {

    List<Category> listEnabled();

    List<Category> listAll();

    Category findById(@Param("id") Long id);

    int insert(Category category);

    int update(Category category);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int countProducts(@Param("id") Long id);
}
