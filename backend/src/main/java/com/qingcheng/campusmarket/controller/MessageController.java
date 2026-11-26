package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.dto.MessageVO;
import com.qingcheng.campusmarket.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products/{productId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public Result<List<MessageVO>> list(@PathVariable Long productId) {
        return Result.ok(messageService.list(productId));
    }

    @PostMapping
    @LoginRequired
    public Result<MessageVO> create(@PathVariable Long productId, @RequestBody Map<String, Object> body) {
        Long parentId = body.get("parentId") == null ? null : Long.valueOf(String.valueOf(body.get("parentId")));
        String content = body.get("content") == null ? "" : String.valueOf(body.get("content"));
        return Result.ok(messageService.create(UserContext.id(), productId, parentId, content));
    }
}
