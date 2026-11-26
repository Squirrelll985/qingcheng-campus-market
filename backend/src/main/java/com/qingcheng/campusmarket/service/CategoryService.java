package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.entity.Category;
import com.qingcheng.campusmarket.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<Category> listEnabled() {
        return categoryMapper.listEnabled();
    }

    public List<Category> listAll() {
        return categoryMapper.listAll();
    }

    @Transactional
    public Category create(Category category) {
        if (!StringUtils.hasText(category.getName())) {
            throw new BizException("分类名称不能为空");
        }
        category.setName(category.getName().trim());
        category.setIcon(StringUtils.hasText(category.getIcon()) ? category.getIcon().trim() : "Goods");
        category.setSort(category.getSort() == null ? 99 : category.getSort());
        category.setStatus(category.getStatus() == null ? 1 : category.getStatus());
        categoryMapper.insert(category);
        return category;
    }

    @Transactional
    public void update(Long id, Category category) {
        Category existing = categoryMapper.findById(id);
        if (existing == null) {
            throw new BizException(404, "分类不存在");
        }
        if (!StringUtils.hasText(category.getName())) {
            throw new BizException("分类名称不能为空");
        }
        category.setId(id);
        category.setName(category.getName().trim());
        category.setIcon(StringUtils.hasText(category.getIcon()) ? category.getIcon().trim() : existing.getIcon());
        category.setSort(category.getSort() == null ? existing.getSort() : category.getSort());
        category.setStatus(category.getStatus() == null ? existing.getStatus() : category.getStatus());
        categoryMapper.update(category);
    }

    @Transactional
    public void changeStatus(Long id, Integer status) {
        Category category = categoryMapper.findById(id);
        if (category == null) {
            throw new BizException(404, "分类不存在");
        }
        if (status != null && status == 0 && categoryMapper.countProducts(id) > 0) {
            throw new BizException("该分类下还有商品，不能直接停用");
        }
        categoryMapper.updateStatus(id, status == null ? 0 : status);
    }
}
