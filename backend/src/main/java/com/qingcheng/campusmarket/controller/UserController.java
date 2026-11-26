package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.dto.PasswordRequest;
import com.qingcheng.campusmarket.dto.ReviewVO;
import com.qingcheng.campusmarket.dto.UserProfileVO;
import com.qingcheng.campusmarket.dto.UserUpdateRequest;
import com.qingcheng.campusmarket.service.ReviewService;
import com.qingcheng.campusmarket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ReviewService reviewService;

    @GetMapping("/{id}")
    public Result<UserProfileVO> publicProfile(@PathVariable Long id) {
        return Result.ok(userService.profile(id));
    }

    @GetMapping("/me")
    @LoginRequired
    public Result<UserProfileVO> me() {
        return Result.ok(userService.profile(UserContext.id()));
    }

    @PutMapping("/me")
    @LoginRequired
    public Result<UserProfileVO> update(@Valid @RequestBody UserUpdateRequest request) {
        return Result.ok(userService.update(UserContext.id(), request));
    }

    @PutMapping("/password")
    @LoginRequired
    public Result<Void> password(@Valid @RequestBody PasswordRequest request) {
        userService.changePassword(UserContext.id(), request);
        return Result.ok();
    }

    @GetMapping("/{id}/reviews")
    public Result<List<ReviewVO>> reviews(@PathVariable Long id) {
        return Result.ok(reviewService.listByUser(id));
    }
}
