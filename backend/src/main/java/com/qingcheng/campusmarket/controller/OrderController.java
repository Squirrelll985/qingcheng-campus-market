package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.PageResult;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.dto.CancelOrderRequest;
import com.qingcheng.campusmarket.dto.OrderCreateRequest;
import com.qingcheng.campusmarket.dto.OrderVO;
import com.qingcheng.campusmarket.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@LoginRequired
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.ok(orderService.create(UserContext.id(), request));
    }

    @GetMapping
    public Result<PageResult<OrderVO>> list(@RequestParam(defaultValue = "buyer") String role,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(orderService.list(UserContext.id(), role, status, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(id, UserContext.id()));
    }

    @PutMapping("/{id}/seller-confirm")
    public Result<OrderVO> sellerConfirm(@PathVariable Long id) {
        return Result.ok(orderService.sellerConfirm(id, UserContext.id()));
    }

    @PutMapping("/{id}/confirm")
    public Result<OrderVO> confirm(@PathVariable Long id) {
        return Result.ok(orderService.confirmTrade(id, UserContext.id()));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @Valid @RequestBody CancelOrderRequest request) {
        orderService.cancel(id, UserContext.id(), request.getReason());
        return Result.ok();
    }
}
