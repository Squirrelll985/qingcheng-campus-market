package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.PageResult;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.dto.ProductQuery;
import com.qingcheng.campusmarket.dto.ProductRequest;
import com.qingcheng.campusmarket.dto.ProductStatusRequest;
import com.qingcheng.campusmarket.dto.ProductVO;
import com.qingcheng.campusmarket.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public Result<PageResult<ProductVO>> list(@ModelAttribute ProductQuery query) {
        return Result.ok(productService.list(query, UserContext.idOrNull()));
    }

    @GetMapping("/hot")
    public Result<List<ProductVO>> hot(@RequestParam(defaultValue = "6") int limit) {
        return Result.ok(productService.hot(limit));
    }

    @GetMapping("/recommend")
    public Result<List<ProductVO>> recommend(@RequestParam(defaultValue = "8") int limit) {
        return Result.ok(productService.recommend(UserContext.idOrNull(), limit));
    }

    @GetMapping("/mine")
    @LoginRequired
    public Result<PageResult<ProductVO>> mine(@ModelAttribute ProductQuery query) {
        return Result.ok(productService.mine(query, UserContext.id()));
    }

    @GetMapping("/favorites")
    @LoginRequired
    public Result<PageResult<ProductVO>> favorites(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "12") int pageSize) {
        return Result.ok(productService.favorites(UserContext.id(), page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<ProductVO> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id, UserContext.idOrNull()));
    }

    @PostMapping
    @LoginRequired
    public Result<ProductVO> create(@Valid @RequestBody ProductRequest request) {
        return Result.ok(productService.create(UserContext.id(), request));
    }

    @PutMapping("/{id}")
    @LoginRequired
    public Result<ProductVO> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return Result.ok(productService.update(UserContext.id(), id, request));
    }

    @PutMapping("/{id}/status")
    @LoginRequired
    public Result<Void> status(@PathVariable Long id, @Valid @RequestBody ProductStatusRequest request) {
        productService.changeStatus(UserContext.id(), id, request.getStatus(), false);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @LoginRequired
    public Result<Void> delete(@PathVariable Long id) {
        productService.changeStatus(UserContext.id(), id, "DELETED", false);
        return Result.ok();
    }

    @PostMapping("/{id}/favorite")
    @LoginRequired
    public Result<Map<String, Boolean>> favorite(@PathVariable Long id) {
        boolean favorited = productService.toggleFavorite(UserContext.id(), id);
        return Result.ok(Collections.singletonMap("favorited", favorited));
    }
}
