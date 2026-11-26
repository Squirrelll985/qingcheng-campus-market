package com.qingcheng.campusmarket.controller;

import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/image")
    @LoginRequired
    public Result<Map<String, String>> image(@RequestParam("file") MultipartFile file) {
        String url = uploadService.saveImage(file);
        return Result.ok(Collections.singletonMap("url", url));
    }
}
