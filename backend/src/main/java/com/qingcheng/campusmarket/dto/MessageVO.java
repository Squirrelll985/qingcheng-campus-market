package com.qingcheng.campusmarket.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageVO {
    private Long id;
    private Long productId;
    private Long userId;
    private String nickname;
    private String avatar;
    private Long parentId;
    private String replyTo;
    private String content;
    private LocalDateTime createdAt;
}
