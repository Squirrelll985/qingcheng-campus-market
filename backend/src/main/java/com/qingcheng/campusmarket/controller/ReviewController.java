package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.dto.ReviewRequest;
import com.qingcheng.campusmarket.dto.ReviewVO;
import com.qingcheng.campusmarket.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @LoginRequired
    public Result<ReviewVO> create(@Valid @RequestBody ReviewRequest request) {
        return Result.ok(reviewService.create(UserContext.id(), request));
    }

    @GetMapping("/product/{productId}")
    public Result<List<ReviewVO>> byProduct(@PathVariable Long productId) {
        return Result.ok(reviewService.listByProduct(productId));
    }

    @GetMapping("/user/{userId}")
    public Result<List<ReviewVO>> byUser(@PathVariable Long userId) {
        return Result.ok(reviewService.listByUser(userId));
    }
}
