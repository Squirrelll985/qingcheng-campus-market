package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.AdminOnly;
import com.qingcheng.campusmarket.common.PageResult;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.dto.AdminStatsVO;
import com.qingcheng.campusmarket.dto.OrderVO;
import com.qingcheng.campusmarket.dto.ProductQuery;
import com.qingcheng.campusmarket.dto.ProductStatusRequest;
import com.qingcheng.campusmarket.dto.ProductVO;
import com.qingcheng.campusmarket.entity.Category;
import com.qingcheng.campusmarket.entity.SystemConfig;
import com.qingcheng.campusmarket.entity.User;
import com.qingcheng.campusmarket.service.AdminService;
import com.qingcheng.campusmarket.service.CategoryService;
import com.qingcheng.campusmarket.service.ProductService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@AdminOnly
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/stats")
    public Result<AdminStatsVO> stats() {
        return Result.ok(adminService.stats());
    }

    @GetMapping("/users")
    public Result<PageResult<User>> users(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(adminService.users(keyword, status, page, pageSize));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> userStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        adminService.changeUserStatus(UserContext.id(), id, body.get("status"));
        return Result.ok();
    }

    @PutMapping("/users/{id}/verify")
    public Result<Void> verify(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        adminService.verifyStudent(id, body.get("verified"));
        return Result.ok();
    }

    @GetMapping("/products")
    public Result<PageResult<ProductVO>> products(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String sort,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int pageSize) {
        ProductQuery query = new ProductQuery();
        query.setKeyword(keyword);
        query.setStatus(status);
        query.setSort(sort == null ? "newest" : sort);
        query.setPage(page);
        query.setPageSize(pageSize);
        return Result.ok(productService.adminList(query));
    }

    @PutMapping("/products/{id}/status")
    public Result<Void> productStatus(@PathVariable Long id, @Valid @RequestBody ProductStatusRequest request) {
        productService.changeStatus(UserContext.id(), id, request.getStatus(), true);
        return Result.ok();
    }

    @GetMapping("/orders")
    public Result<PageResult<OrderVO>> orders(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(adminService.orders(keyword, status, page, pageSize));
    }

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.ok(categoryService.listAll());
    }

    @PostMapping("/categories")
    public Result<Category> createCategory(@RequestBody Category category) {
        return Result.ok(categoryService.create(category));
    }

    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        categoryService.update(id, category);
        return Result.ok();
    }

    @PutMapping("/categories/{id}/status")
    public Result<Void> categoryStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        categoryService.changeStatus(id, body.get("status"));
        return Result.ok();
    }

    @GetMapping("/configs")
    public Result<List<SystemConfig>> configs() {
        return Result.ok(adminService.configs());
    }

    @PutMapping("/configs")
    public Result<Void> updateConfigs(@RequestBody Map<String, String> body) {
        adminService.updateConfigs(body);
        return Result.ok();
    }
}
