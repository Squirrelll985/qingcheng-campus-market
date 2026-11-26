package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.common.PageResult;
import com.qingcheng.campusmarket.dto.ProductQuery;
import com.qingcheng.campusmarket.dto.ProductRequest;
import com.qingcheng.campusmarket.dto.ProductVO;
import com.qingcheng.campusmarket.entity.Favorite;
import com.qingcheng.campusmarket.entity.Product;
import com.qingcheng.campusmarket.entity.ProductView;
import com.qingcheng.campusmarket.mapper.CategoryMapper;
import com.qingcheng.campusmarket.mapper.FavoriteMapper;
import com.qingcheng.campusmarket.mapper.ProductImageMapper;
import com.qingcheng.campusmarket.mapper.ProductMapper;
import com.qingcheng.campusmarket.mapper.ProductViewMapper;
import com.qingcheng.campusmarket.mapper.UserMapper;
import com.qingcheng.campusmarket.util.PinyinUtil;
import com.qingcheng.campusmarket.util.SearchUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Set<String> CONDITIONS = new HashSet<>(Arrays.asList(
            "全新", "几乎全新", "轻微使用痕迹", "明显使用痕迹"
    ));

    private final ProductMapper productMapper;
    private final ProductImageMapper imageMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final ProductViewMapper viewMapper;
    private final UserMapper userMapper;

    @Value("${app.search.fulltext-enabled:true}")
    private boolean fulltextEnabled;

    public PageResult<ProductVO> list(ProductQuery query, Long viewerId) {
        normalize(query);
        query.setViewerId(viewerId);
        query.setFulltext(fulltextEnabled);
        if (!StringUtils.hasText(query.getStatus())) {
            query.setStatus("ON_SALE");
        }
        List<ProductVO> records = productMapper.list(query);
        long total = productMapper.count(query);
        return PageResult.of(records, total, query.getPage(), query.getLimit());
    }

    public PageResult<ProductVO> mine(ProductQuery query, Long sellerId) {
        normalize(query);
        query.setSellerId(sellerId);
        query.setViewerId(sellerId);
        query.setFulltext(fulltextEnabled);
        if (!StringUtils.hasText(query.getStatus())) {
            query.setStatus("ALL");
        }
        List<ProductVO> records = productMapper.list(query);
        long total = productMapper.count(query);
        return PageResult.of(records, total, query.getPage(), query.getLimit());
    }

    public PageResult<ProductVO> adminList(ProductQuery query) {
        normalize(query);
        query.setFulltext(false);
        query.setViewerId(null);
        if (!StringUtils.hasText(query.getStatus())) {
            query.setStatus("ALL");
        }
        List<ProductVO> records = productMapper.list(query);
        long total = productMapper.count(query);
        return PageResult.of(records, total, query.getPage(), query.getLimit());
    }

    public ProductVO detail(Long id, Long viewerId) {
        ProductVO vo = productMapper.findVO(id, viewerId);
        if (vo == null) {
            throw new BizException(404, "商品不存在或已被删除");
        }
        if ("DELETED".equals(vo.getStatus()) && !isOwnerOrAdmin(vo.getSellerId(), viewerId)) {
            throw new BizException(404, "商品不存在或已被删除");
        }
        vo.setImages(imageMapper.listUrls(id));
        if (viewerId != null && !viewerId.equals(vo.getSellerId())) {
            ProductView recent = new ProductView();
            recent.setUserId(viewerId);
            recent.setProductId(id);
            recent.setCreatedAt(LocalDateTime.now().minusMinutes(30));
            if (viewMapper.countRecent(recent) == 0) {
                ProductView view = new ProductView();
                view.setUserId(viewerId);
                view.setProductId(id);
                view.setCreatedAt(LocalDateTime.now());
                viewMapper.insert(view);
                productMapper.incrementView(id);
                vo.setViewCount((vo.getViewCount() == null ? 0 : vo.getViewCount()) + 1);
            }
        }
        return vo;
    }

    public List<ProductVO> hot(int limit) {
        return productMapper.hot(Math.min(Math.max(limit, 1), 20));
    }

    public List<ProductVO> recommend(Long userId, int limit) {
        int size = Math.min(Math.max(limit, 1), 20);
        if (userId == null) {
            return productMapper.hot(size);
        }
        List<ProductVO> list = productMapper.recommend(userId, size);
        return list.isEmpty() ? productMapper.hot(size) : list;
    }

    @Transactional
    public ProductVO create(Long sellerId, ProductRequest request) {
        validateRequest(request);
        Product product = new Product();
        product.setSellerId(sellerId);
        product.setCategoryId(request.getCategoryId());
        product.setTitle(request.getTitle().trim());
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setConditionLevel(request.getConditionLevel());
        product.setTradeLocation(request.getTradeLocation().trim());
        product.setStatus("ON_SALE");
        product.setViewCount(0);
        product.setFavoriteCount(0);
        product.setSearchText(PinyinUtil.buildSearchText(product.getTitle() + " " + product.getDescription()));
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.insert(product);
        imageMapper.batchInsert(product.getId(), request.getImages());
        return detail(product.getId(), sellerId);
    }

    @Transactional
    public ProductVO update(Long userId, Long productId, ProductRequest request) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BizException(404, "商品不存在");
        }
        if (!product.getSellerId().equals(userId)) {
            throw new BizException(403, "只能编辑自己发布的商品");
        }
        if ("LOCKED".equals(product.getStatus()) || "SOLD".equals(product.getStatus())) {
            throw new BizException("交易中的商品不能编辑");
        }
        validateRequest(request);
        product.setCategoryId(request.getCategoryId());
        product.setTitle(request.getTitle().trim());
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setConditionLevel(request.getConditionLevel());
        product.setTradeLocation(request.getTradeLocation().trim());
        product.setSearchText(PinyinUtil.buildSearchText(product.getTitle() + " " + product.getDescription()));
        productMapper.update(product);
        imageMapper.deleteByProductId(productId);
        imageMapper.batchInsert(productId, request.getImages());
        return detail(productId, userId);
    }

    @Transactional
    public void changeStatus(Long userId, Long productId, String status, boolean admin) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BizException(404, "商品不存在");
        }
        if (!admin && !product.getSellerId().equals(userId)) {
            throw new BizException(403, "只能操作自己发布的商品");
        }
        if ("LOCKED".equals(product.getStatus()) || "SOLD".equals(product.getStatus())) {
            throw new BizException("交易中或已售出的商品不能执行该操作");
        }
        if (!Arrays.asList("ON_SALE", "OFF_SHELF", "DELETED").contains(status)) {
            throw new BizException("不支持的商品状态");
        }
        if ("ON_SALE".equals(status)) {
            if (categoryMapper.findById(product.getCategoryId()).getStatus() != 1) {
                throw new BizException("该分类已停用，暂时不能上架");
            }
        }
        productMapper.updateStatus(productId, status);
    }

    @Transactional
    public boolean toggleFavorite(Long userId, Long productId) {
        Product product = productMapper.findById(productId);
        if (product == null || "DELETED".equals(product.getStatus())) {
            throw new BizException(404, "商品不存在");
        }
        int count = favoriteMapper.count(userId, productId);
        if (count > 0) {
            favoriteMapper.delete(userId, productId);
            productMapper.decrementFavorite(productId);
            return false;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(favorite);
        productMapper.incrementFavorite(productId);
        return true;
    }

    public PageResult<ProductVO> favorites(Long userId, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 60);
        int offset = (safePage - 1) * safeSize;
        List<ProductVO> records = productMapper.favorites(userId, offset, safeSize);
        long total = productMapper.countFavorites(userId);
        return PageResult.of(records, total, safePage, safeSize);
    }

    public long countBySeller(Long sellerId, String status) {
        return productMapper.countBySeller(sellerId, status);
    }

    private void validateRequest(ProductRequest request) {
        com.qingcheng.campusmarket.entity.Category category = categoryMapper.findById(request.getCategoryId());
        if (category == null || category.getStatus() != 1) {
            throw new BizException("所选分类不可用");
        }
        if (!CONDITIONS.contains(request.getConditionLevel())) {
            throw new BizException("请选择正确的商品成色");
        }
        if (request.getOriginalPrice() != null
                && request.getOriginalPrice().compareTo(request.getPrice()) < 0) {
            throw new BizException("原价不能低于售价");
        }
        if (request.getPrice() != null && request.getPrice().compareTo(new BigDecimal("999999.99")) > 0) {
            throw new BizException("价格超出允许范围");
        }
        List<String> images = request.getImages() == null ? Collections.emptyList() : request.getImages();
        for (String image : images) {
            if (image == null || !image.startsWith("/uploads/")) {
                throw new BizException("图片地址不合法，请重新上传");
            }
        }
    }

    private boolean isOwnerOrAdmin(Long ownerId, Long viewerId) {
        if (viewerId == null) {
            return false;
        }
        if (ownerId.equals(viewerId)) {
            return true;
        }
        com.qingcheng.campusmarket.entity.User viewer = userMapper.findById(viewerId);
        return viewer != null && "ADMIN".equals(viewer.getRole());
    }

    private void normalize(ProductQuery query) {
        if (query == null) {
            throw new BizException("查询条件不能为空");
        }
        query.setKeyword(SearchUtil.cleanKeyword(query.getKeyword()));
        query.setPage(query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage());
        query.setPageSize(query.getPageSize() == null ? 12 : Math.min(Math.max(query.getPageSize(), 1), 60));
    }
}
